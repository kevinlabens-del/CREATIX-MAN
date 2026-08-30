package com.creatix.man.data

import com.creatix.man.engine.ActorTrack
import com.creatix.man.engine.CreatixAction
import com.creatix.man.engine.Direction
import com.creatix.man.engine.Easing
import com.creatix.man.engine.EffectType
import com.creatix.man.engine.Pose
import com.creatix.man.engine.SceneEffectCue
import com.creatix.man.engine.SketchDefinition
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class CatalogParser(
    private val appVersionCode: Int,
) {
    fun parse(text: String, source: CatalogSource): CatalogSnapshot {
        try {
            val root = JSONObject(text)
            requireCatalog(root.optInt("schemaVersion", -1) == SUPPORTED_SCHEMA) {
                "Version de schéma non prise en charge"
            }
            val catalogVersion = root.optInt("catalogVersion", -1)
            requireCatalog(catalogVersion >= 1) { "Version de catalogue invalide" }
            val entries = root.getJSONArray("animations")
            requireCatalog(entries.length() in 1..MAX_ANIMATIONS) {
                "Le catalogue contient trop d'animations"
            }

            val seenIds = mutableSetOf<String>()
            val items = buildList {
                entries.forEachObject { animationJson ->
                    val item = parseAnimation(animationJson, source)
                    requireCatalog(seenIds.add(item.sketch.id)) {
                        "Identifiant dupliqué : ${item.sketch.id}"
                    }
                    add(item)
                }
            }
            return CatalogSnapshot(catalogVersion, items, source)
        } catch (exception: CatalogException) {
            throw exception
        } catch (exception: JSONException) {
            throw CatalogException("Catalogue JSON illisible", exception)
        } catch (exception: IllegalArgumentException) {
            throw CatalogException("Catalogue invalide : ${exception.message}", exception)
        }
    }

    private fun parseAnimation(json: JSONObject, source: CatalogSource): AnimationItem {
        val id = json.getString("id")
        requireCatalog(ID_PATTERN.matches(id)) { "Identifiant d'animation invalide" }
        val name = json.getString("name").validatedText("nom", 2, 64)
        val description = json.getString("description").validatedText("description", 2, 240)
        val category = json.getString("category").validatedText("catégorie", 2, 40)
        val version = json.optInt("version", -1)
        val minAppVersion = json.optInt("minAppVersion", -1)
        requireCatalog(version >= 1 && minAppVersion >= 1) { "Versions invalides pour $id" }

        val tracksJson = json.getJSONArray("tracks")
        requireCatalog(tracksJson.length() in 1..MAX_TRACKS) { "Nombre de personnages invalide pour $id" }
        var totalActions = 0
        val tracks = buildList {
            tracksJson.forEachObject { trackJson ->
                val actorId = trackJson.getString("actorId")
                requireCatalog(ACTOR_PATTERN.matches(actorId)) { "Identifiant de personnage invalide" }
                val actionsJson = trackJson.getJSONArray("actions")
                requireCatalog(actionsJson.length() in 1..MAX_ACTIONS_PER_TRACK) {
                    "Trop d'actions pour $actorId"
                }
                totalActions += actionsJson.length()
                requireCatalog(totalActions <= MAX_TOTAL_ACTIONS) { "Trop d'actions dans $id" }
                val actions = buildList {
                    actionsJson.forEachObject { add(parseAction(it)) }
                }
                add(ActorTrack(actorId, actions))
            }
        }

        val sceneEffectsJson = json.optJSONArray("sceneEffects")
        val sceneEffects = buildList {
            if (sceneEffectsJson != null) {
                requireCatalog(sceneEffectsJson.length() <= MAX_SCENE_EFFECTS) {
                    "Trop d'effets de scène dans $id"
                }
                sceneEffectsJson.forEachObject { add(parseSceneEffect(it)) }
            }
        }

        val sketch = SketchDefinition(
            id = id,
            name = name,
            description = description,
            category = category,
            version = version,
            minAppVersion = minAppVersion,
            tracks = tracks,
            sceneEffects = sceneEffects,
        )
        requireCatalog(sketch.durationMs in MIN_SKETCH_DURATION_MS..MAX_SKETCH_DURATION_MS) {
            "La durée de $id doit être comprise entre 30 et 120 secondes"
        }
        return AnimationItem(
            sketch = sketch,
            accentColorArgb = parseColor(json.optString("accentColor", "#00E5FF")),
            available = json.optBoolean("available", true) && minAppVersion <= appVersionCode,
            source = source,
        )
    }

    private fun parseAction(json: JSONObject): CreatixAction = when (json.getString("type")) {
        "spawn" -> CreatixAction.Spawn(
            x = normalized(json, "x"),
            y = normalized(json, "y"),
            scale = rangedFloat(json, "scale", 1f, 0.25f, 3f),
            colorArgb = parseColor(json.optString("color", "#00E5FF")),
            durationMs = duration(json, 1L),
        )
        "delay" -> CreatixAction.Delay(duration(json))
        "look" -> CreatixAction.LookAround(duration(json))
        "move" -> CreatixAction.Move(
            toX = normalized(json, "toX"),
            toY = normalized(json, "toY"),
            durationMs = duration(json),
            pose = enumValue<Pose>(json.getString("pose"), "pose"),
            direction = json.optString("direction").takeIf(String::isNotBlank)?.let {
                enumValue<Direction>(it, "direction")
            },
            easing = enumValue(json.optString("easing", "LINEAR"), "easing"),
        )
        "pose" -> CreatixAction.HoldPose(
            pose = enumValue(json.getString("pose"), "pose"),
            durationMs = duration(json),
        )
        "transform" -> CreatixAction.Transform(
            rotation = json.optionalFloat("rotation", -720f, 720f),
            scale = json.optionalFloat("scale", 0.25f, 3f),
            alpha = json.optionalFloat("alpha", 0f, 1f),
            durationMs = duration(json),
            easing = enumValue(json.optString("easing", "EASE_IN_OUT"), "easing"),
        )
        "effect" -> CreatixAction.Effect(
            type = enumValue<EffectType>(json.getString("effect"), "effet"),
            durationMs = duration(json),
            intensity = rangedFloat(json, "intensity", 1f, 0.1f, 3f),
        )
        "sound" -> {
            val cue = json.getString("cue")
            requireCatalog(cue in ALLOWED_SOUND_CUES) { "Son non autorisé" }
            CreatixAction.PlaySound(cue)
        }
        "despawn" -> CreatixAction.Despawn(
            toX = json.optionalNormalized("toX"),
            toY = json.optionalNormalized("toY"),
            durationMs = duration(json, 400L),
            easing = enumValue(json.optString("easing", "EASE_IN"), "easing"),
        )
        else -> throw CatalogException("Type d'action non autorisé")
    }

    private fun parseSceneEffect(json: JSONObject): SceneEffectCue {
        val startMs = json.optLong("startMs", -1L)
        val durationMs = json.optLong("durationMs", -1L)
        requireCatalog(startMs in 0..MAX_SKETCH_DURATION_MS) { "Début d'effet de scène invalide" }
        requireCatalog(durationMs in 1..MAX_ACTION_DURATION_MS) { "Durée d'effet de scène invalide" }
        requireCatalog(startMs + durationMs <= MAX_SKETCH_DURATION_MS) { "Effet de scène trop long" }
        return SceneEffectCue(
            type = enumValue(json.getString("effect"), "effet de scène"),
            startMs = startMs,
            durationMs = durationMs,
            intensity = rangedFloat(json, "intensity", 1f, 0.1f, 3f),
            colorArgb = parseColor(json.optString("color", "#00E5FF")),
        )
    }

    private fun duration(json: JSONObject, default: Long? = null): Long {
        val value = (if (json.has("durationMs")) json.getLong("durationMs") else default)
            ?: throw CatalogException("Durée d'action manquante")
        requireCatalog(value in 0..MAX_ACTION_DURATION_MS) { "Durée d'action invalide" }
        return value
    }

    private fun normalized(json: JSONObject, key: String): Float =
        rangedFloat(json, key, null, -0.25f, 1.25f)

    private fun JSONObject.optionalNormalized(key: String): Float? =
        if (has(key)) rangedFloat(this, key, null, -0.25f, 1.25f) else null

    private fun JSONObject.optionalFloat(key: String, minimum: Float, maximum: Float): Float? =
        if (has(key)) rangedFloat(this, key, null, minimum, maximum) else null

    private fun rangedFloat(
        json: JSONObject,
        key: String,
        default: Float?,
        minimum: Float,
        maximum: Float,
    ): Float {
        val value = (if (json.has(key)) json.getDouble(key).toFloat() else default)
            ?: throw CatalogException("Valeur $key manquante")
        requireCatalog(value.isFinite() && value in minimum..maximum) {
            "Valeur $key invalide"
        }
        return value
    }

    private inline fun <reified T : Enum<T>> enumValue(raw: String, field: String): T = try {
        enumValueOf(raw.uppercase())
    } catch (_: IllegalArgumentException) {
        throw CatalogException("Valeur $field non autorisée")
    }

    private fun parseColor(value: String): Int {
        val hex = value.removePrefix("#")
        requireCatalog(hex.length == 6 || hex.length == 8) { "Couleur invalide" }
        val withAlpha = if (hex.length == 6) "FF$hex" else hex
        return withAlpha.toLongOrNull(16)?.toInt() ?: throw CatalogException("Couleur invalide")
    }

    private fun String.validatedText(field: String, minimum: Int, maximum: Int): String {
        val clean = trim()
        requireCatalog(clean.length in minimum..maximum && !clean.contains('<')) { "Champ $field invalide" }
        return clean
    }

    private fun requireCatalog(condition: Boolean, message: () -> String) {
        if (!condition) throw CatalogException(message())
    }

    private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
        for (index in 0 until length()) block(getJSONObject(index))
    }

    companion object {
        const val MAX_CATALOG_BYTES = 512 * 1024
        private const val SUPPORTED_SCHEMA = 1
        private const val MAX_ANIMATIONS = 100
        private const val MAX_TRACKS = 4
        private const val MAX_ACTIONS_PER_TRACK = 64
        private const val MAX_TOTAL_ACTIONS = 128
        private const val MAX_SCENE_EFFECTS = 16
        private const val MIN_SKETCH_DURATION_MS = 30_000L
        private const val MAX_ACTION_DURATION_MS = 60_000L
        private const val MAX_SKETCH_DURATION_MS = 120_000L
        private val ID_PATTERN = Regex("[a-z0-9][a-z0-9-]{0,47}")
        private val ACTOR_PATTERN = Regex("[a-z0-9][a-z0-9_-]{0,31}")
        private val ALLOWED_SOUND_CUES = setOf(
            "hello",
            "impact",
            "retro_error",
            "pixel",
            "pop",
            "rope",
            "jump",
            "zap",
            "victory",
        )
    }
}
