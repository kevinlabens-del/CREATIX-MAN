package com.creatix.man.engine

object DemoSketches {
    private const val CYAN = 0xFF00E5FF.toInt()
    private const val MAGENTA = 0xFFFF3CAC.toInt()
    private const val LIME = 0xFFB7FF3C.toInt()

    val all: List<SketchDefinition> = listOf(
        walker(),
        fall(),
        windowsPanic(),
        pixelAttack(),
        climber(),
        versus(),
    )

    fun find(id: String): SketchDefinition? = all.firstOrNull { it.id == id }

    private fun walker() = soloSketch(
        id = "walker",
        name = "THE WALKER",
        description = "Une promenade tourne au spectacle : portail, cascades, danse pixel et sortie supersonique.",
        category = "Classiques",
        color = CYAN,
        actions = listOf(
            spawn(-0.12f, 0.78f, CYAN),
            move(0.25f, 0.78f, 2_800L, Pose.WALK),
            CreatixAction.LookAround(1_500L),
            CreatixAction.HoldPose(Pose.POINT, 1_200L),
            move(0.48f, 0.78f, 2_200L, Pose.WALK),
            CreatixAction.HoldPose(Pose.USE_OBJECT, 1_500L),
            CreatixAction.Effect(EffectType.PORTAL, 2_000L, 1.1f),
            move(0.62f, 0.60f, 1_200L, Pose.JUMP),
            move(0.76f, 0.78f, 900L, Pose.JUMP),
            CreatixAction.Effect(EffectType.IMPACT, 600L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_300L),
            CreatixAction.HoldPose(Pose.DANCE, 3_000L),
            CreatixAction.HoldPose(Pose.WAVE, 1_500L),
            move(0.32f, 0.78f, 2_300L, Pose.RUN, Direction.LEFT),
            CreatixAction.Effect(EffectType.PIXEL_BURST, 1_500L, 1.2f),
            CreatixAction.HoldPose(Pose.PANIC, 1_500L),
            CreatixAction.HoldPose(Pose.DANCE, 2_500L),
            move(1.08f, 0.78f, 3_000L, Pose.RUN),
            CreatixAction.Despawn(1.18f, 0.78f, 1_200L),
        ),
        sceneEffects = cinematicScene(34_000L, CYAN),
    )

    private fun fall() = soloSketch(
        id = "fall",
        name = "THE FALL",
        description = "Une double chute spectaculaire suivie d'une escalade d'icônes et d'une fuite par portail.",
        category = "Cascades",
        color = CYAN,
        actions = listOf(
            spawn(0.55f, -0.15f, CYAN, 300L),
            move(0.55f, 0.78f, 1_600L, Pose.FALL, easing = Easing.BOUNCE),
            CreatixAction.Effect(EffectType.IMPACT, 500L, 1.4f),
            CreatixAction.HoldPose(Pose.GET_UP, 1_200L),
            CreatixAction.LookAround(1_100L),
            move(0.14f, 0.76f, 2_000L, Pose.RUN, Direction.LEFT),
            move(0.35f, 0.65f, 2_000L, Pose.CLIMB),
            move(0.62f, 0.55f, 2_000L, Pose.CLIMB),
            move(0.84f, 0.44f, 1_800L, Pose.JUMP),
            CreatixAction.HoldPose(Pose.HANG, 1_500L),
            CreatixAction.HoldPose(Pose.PANIC, 1_200L),
            move(0.66f, 0.78f, 1_500L, Pose.FALL),
            CreatixAction.Effect(EffectType.IMPACT, 500L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_300L),
            move(0.22f, 0.78f, 2_200L, Pose.RUN, Direction.LEFT),
            move(0.50f, 0.58f, 1_200L, Pose.JUMP),
            CreatixAction.Transform(rotation = 720f, durationMs = 1_200L),
            move(0.76f, 0.78f, 1_000L, Pose.FALL),
            CreatixAction.Effect(EffectType.IMPACT, 500L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_200L),
            CreatixAction.HoldPose(Pose.DANCE, 2_000L),
            CreatixAction.Effect(EffectType.PORTAL, 1_800L),
            move(1.12f, 0.44f, 2_000L, Pose.RUN),
            CreatixAction.Despawn(1.20f, 0.40f, 900L),
        ),
        sceneEffects = iconScene(36_000L, CYAN),
    )

    private fun windowsPanic() = soloSketch(
        id = "windows-panic",
        name = "WINDOWS PANIC",
        description = "CREATIX'MAN escalade et ferme une avalanche de fausses fenêtres avant le grand bug final.",
        category = "Rétro PC",
        color = MAGENTA,
        actions = listOf(
            spawn(0.08f, 0.78f, CYAN),
            move(0.38f, 0.78f, 2_200L, Pose.WALK),
            CreatixAction.HoldPose(Pose.USE_OBJECT, 1_500L),
            CreatixAction.Effect(EffectType.RETRO_WINDOW, 3_000L),
            CreatixAction.HoldPose(Pose.PANIC, 1_500L),
            move(0.72f, 0.60f, 1_600L, Pose.JUMP),
            CreatixAction.HoldPose(Pose.PUSH, 1_500L),
            move(0.48f, 0.46f, 1_600L, Pose.JUMP, Direction.LEFT),
            CreatixAction.HoldPose(Pose.PUSH, 1_500L),
            move(0.28f, 0.32f, 1_800L, Pose.CLIMB, Direction.LEFT),
            CreatixAction.HoldPose(Pose.USE_OBJECT, 1_500L),
            CreatixAction.Effect(EffectType.SCREEN_GLITCH, 1_200L),
            move(0.40f, 0.78f, 1_400L, Pose.FALL),
            CreatixAction.Effect(EffectType.IMPACT, 500L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_300L),
            move(0.78f, 0.78f, 2_000L, Pose.RUN),
            CreatixAction.Effect(EffectType.RETRO_WINDOW, 2_500L),
            CreatixAction.Effect(EffectType.LIGHTNING, 1_000L),
            CreatixAction.HoldPose(Pose.DANCE, 2_500L),
            CreatixAction.HoldPose(Pose.WAVE, 1_500L),
            move(-0.12f, 0.78f, 2_200L, Pose.RUN, Direction.LEFT),
            CreatixAction.Despawn(-0.20f, 0.78f, 900L),
        ),
        sceneEffects = listOf(
            scene(EffectType.SPOTLIGHT, 0L, 36_000L, 0.8f, MAGENTA),
            scene(EffectType.RETRO_WINDOW, 4_000L, 24_000L, 0.85f, MAGENTA),
            scene(EffectType.LASER_GRID, 9_000L, 19_000L, 0.8f, MAGENTA),
            scene(EffectType.LIGHTNING, 27_000L, 4_000L, 0.9f, MAGENTA),
            scene(EffectType.CONFETTI, 31_000L, 5_000L, 1.2f, MAGENTA),
        ),
    )

    private fun pixelAttack() = soloSketch(
        id = "pixel-attack",
        name = "PIXEL ATTACK",
        description = "Une tempête de pixels poursuit CREATIX'MAN à travers portails, lasers et acrobaties.",
        category = "Effets",
        color = LIME,
        actions = listOf(
            spawn(0.15f, 0.78f, LIME),
            move(0.40f, 0.78f, 2_000L, Pose.WALK),
            CreatixAction.LookAround(1_200L),
            CreatixAction.Effect(EffectType.PIXEL_BURST, 2_000L, 1.35f),
            CreatixAction.HoldPose(Pose.PANIC, 1_300L),
            move(0.80f, 0.78f, 2_000L, Pose.RUN),
            move(0.62f, 0.58f, 1_200L, Pose.JUMP, Direction.LEFT),
            move(0.88f, 0.78f, 1_000L, Pose.JUMP),
            CreatixAction.Effect(EffectType.SCREEN_GLITCH, 1_200L),
            move(0.45f, 0.78f, 1_300L, Pose.SLIDE, Direction.LEFT),
            CreatixAction.HoldPose(Pose.GET_UP, 1_000L),
            CreatixAction.Effect(EffectType.LIGHTNING, 1_200L),
            move(0.18f, 0.78f, 2_000L, Pose.RUN, Direction.LEFT),
            CreatixAction.Effect(EffectType.PORTAL, 1_800L),
            move(0.42f, 0.55f, 1_200L, Pose.JUMP),
            move(0.68f, 0.36f, 1_200L, Pose.CLIMB),
            CreatixAction.HoldPose(Pose.HANG, 1_300L),
            CreatixAction.Effect(EffectType.PIXEL_BURST, 1_800L, 1.5f),
            move(0.52f, 0.78f, 1_400L, Pose.FALL),
            CreatixAction.Effect(EffectType.IMPACT, 500L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_200L),
            CreatixAction.HoldPose(Pose.DANCE, 2_500L),
            CreatixAction.HoldPose(Pose.WAVE, 1_300L),
            CreatixAction.Effect(EffectType.CONFETTI, 1_800L),
            CreatixAction.Despawn(1.15f, 0.78f, 1_000L),
        ),
        sceneEffects = cinematicScene(36_000L, LIME),
    )

    private fun climber() = soloSketch(
        id = "climber",
        name = "THE CLIMBER",
        description = "Le grand parcours : sept icônes simulées, corde, sauts, chute et célébration au sommet.",
        category = "Cascades",
        color = CYAN,
        actions = listOf(
            spawn(0.50f, 1.10f, CYAN),
            move(0.14f, 0.76f, 2_000L, Pose.CLIMB, Direction.LEFT),
            CreatixAction.LookAround(1_000L),
            CreatixAction.HoldPose(Pose.POINT, 1_000L),
            move(0.35f, 0.65f, 2_000L, Pose.JUMP),
            CreatixAction.HoldPose(Pose.HANG, 1_000L),
            move(0.62f, 0.55f, 2_000L, Pose.CLIMB),
            CreatixAction.HoldPose(Pose.WAVE, 1_000L),
            move(0.84f, 0.44f, 1_800L, Pose.JUMP),
            CreatixAction.HoldPose(Pose.HANG, 1_200L),
            move(0.66f, 0.33f, 1_800L, Pose.CLIMB, Direction.LEFT),
            CreatixAction.HoldPose(Pose.PANIC, 1_200L),
            move(0.40f, 0.24f, 1_800L, Pose.CLIMB, Direction.LEFT),
            CreatixAction.HoldPose(Pose.USE_OBJECT, 1_400L),
            CreatixAction.Effect(EffectType.LIGHTNING, 1_000L),
            move(0.16f, 0.15f, 1_800L, Pose.CLIMB, Direction.LEFT),
            CreatixAction.HoldPose(Pose.DANCE, 2_500L),
            CreatixAction.Effect(EffectType.PIXEL_BURST, 1_200L),
            move(0.66f, 0.33f, 1_500L, Pose.FALL),
            CreatixAction.Effect(EffectType.IMPACT, 500L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_200L),
            move(0.84f, 0.44f, 1_200L, Pose.RUN),
            move(0.62f, 0.55f, 1_000L, Pose.JUMP, Direction.LEFT),
            move(0.35f, 0.65f, 1_000L, Pose.JUMP, Direction.LEFT),
            move(0.14f, 0.76f, 1_200L, Pose.JUMP, Direction.LEFT),
            CreatixAction.HoldPose(Pose.WAVE, 1_200L),
            move(-0.12f, 0.78f, 1_800L, Pose.RUN, Direction.LEFT),
            CreatixAction.Despawn(-0.20f, 0.78f, 900L),
        ),
        sceneEffects = iconScene(38_000L, CYAN),
    )

    private fun versus(): SketchDefinition {
        val leftActions = duelActions(-0.12f, 1.16f, CYAN, Direction.RIGHT)
        val rightActions = duelActions(1.12f, -0.16f, MAGENTA, Direction.LEFT)
        return SketchDefinition(
            id = "versus",
            name = "CREATIX'MAN VS CREATIX'MAN",
            description = "Duel acrobatique sur les icônes, décharge pixel, échange de places et final synchronisé.",
            category = "Duo",
            version = 2,
            minAppVersion = 2,
            tracks = listOf(ActorTrack("cyan", leftActions), ActorTrack("magenta", rightActions)),
            sceneEffects = listOf(
                scene(EffectType.SPOTLIGHT, 0L, 36_000L, 0.85f, MAGENTA),
                scene(EffectType.LASER_GRID, 4_000L, 25_000L, 0.9f, MAGENTA),
                scene(EffectType.ICON_GRID, 10_000L, 20_000L, 0.9f, CYAN),
                scene(EffectType.LIGHTNING, 28_000L, 4_000L, 1.1f, MAGENTA),
                scene(EffectType.CONFETTI, 31_000L, 5_000L, 1.3f, MAGENTA),
            ),
        )
    }

    private fun duelActions(
        spawnX: Float,
        exitX: Float,
        color: Int,
        direction: Direction,
    ): List<CreatixAction> {
        val mirrored = direction == Direction.LEFT
        fun x(left: Float, right: Float) = if (mirrored) right else left
        val opposite = if (direction == Direction.RIGHT) Direction.LEFT else Direction.RIGHT
        return listOf(
            spawn(spawnX, 0.78f, color),
            move(x(0.32f, 0.68f), 0.78f, 2_400L, Pose.RUN, direction),
            CreatixAction.LookAround(1_000L),
            CreatixAction.HoldPose(Pose.POINT, 1_000L),
            CreatixAction.HoldPose(Pose.PUSH, 1_500L),
            move(x(0.48f, 0.52f), 0.78f, 1_300L, Pose.RUN, direction),
            CreatixAction.HoldPose(Pose.KICK, 1_000L),
            move(x(0.20f, 0.80f), 0.78f, 1_500L, Pose.SLIDE, opposite),
            CreatixAction.HoldPose(Pose.GET_UP, 1_000L),
            move(x(0.35f, 0.65f), 0.65f, 1_300L, Pose.JUMP, direction),
            move(0.50f, 0.55f, 1_500L, Pose.CLIMB, direction),
            CreatixAction.Effect(EffectType.PIXEL_BURST, 1_300L),
            move(x(0.35f, 0.65f), 0.78f, 1_300L, Pose.FALL, opposite),
            CreatixAction.Effect(EffectType.IMPACT, 500L),
            CreatixAction.HoldPose(Pose.GET_UP, 1_100L),
            CreatixAction.HoldPose(Pose.PANIC, 1_100L),
            move(x(0.72f, 0.28f), 0.78f, 2_000L, Pose.RUN, direction),
            CreatixAction.LookAround(1_000L),
            move(x(0.66f, 0.40f), 0.33f, 1_800L, Pose.CLIMB, opposite),
            CreatixAction.HoldPose(Pose.HANG, 1_200L),
            move(x(0.40f, 0.66f), 0.24f, 1_300L, Pose.JUMP, opposite),
            CreatixAction.HoldPose(Pose.DANCE, 2_500L),
            CreatixAction.HoldPose(Pose.WAVE, 1_200L),
            CreatixAction.Effect(EffectType.LIGHTNING, 1_000L),
            CreatixAction.HoldPose(Pose.DANCE, 2_000L),
            move(exitX, 0.78f, 2_200L, Pose.RUN, direction),
            CreatixAction.Despawn(exitX, 0.78f, 900L),
        )
    }

    private fun soloSketch(
        id: String,
        name: String,
        description: String,
        category: String,
        color: Int,
        actions: List<CreatixAction>,
        sceneEffects: List<SceneEffectCue>,
    ) = SketchDefinition(
        id = id,
        name = name,
        description = description,
        category = category,
        version = 2,
        minAppVersion = 2,
        tracks = listOf(ActorTrack("creatix", actions)),
        sceneEffects = sceneEffects.map { effect ->
            if (effect.colorArgb == CYAN) effect.copy(colorArgb = color) else effect
        },
    )

    private fun cinematicScene(durationMs: Long, color: Int) = listOf(
        scene(EffectType.SPOTLIGHT, 0L, durationMs, 0.8f, color),
        scene(EffectType.PORTAL, 7_000L, 6_000L, 1.0f, color),
        scene(EffectType.SPEED_LINES, 12_000L, 15_000L, 0.9f, color),
        scene(EffectType.LASER_GRID, 17_000L, 10_000L, 0.7f, color),
        scene(EffectType.CONFETTI, durationMs - 5_000L, 5_000L, 1.2f, color),
    )

    private fun iconScene(durationMs: Long, color: Int) = listOf(
        scene(EffectType.SPOTLIGHT, 0L, durationMs, 0.8f, color),
        scene(EffectType.ICON_GRID, 4_000L, durationMs - 7_000L, 1.15f, color),
        scene(EffectType.LIGHTNING, 16_000L, 5_000L, 0.8f, color),
        scene(EffectType.SPEED_LINES, 22_000L, durationMs - 22_000L, 0.8f, color),
        scene(EffectType.CONFETTI, durationMs - 6_000L, 6_000L, 1.2f, color),
    )

    private fun spawn(x: Float, y: Float, color: Int, durationMs: Long = 400L) =
        CreatixAction.Spawn(x, y, colorArgb = color, durationMs = durationMs)

    private fun move(
        x: Float,
        y: Float,
        durationMs: Long,
        pose: Pose,
        direction: Direction? = null,
        easing: Easing = Easing.EASE_IN_OUT,
    ) = CreatixAction.Move(x, y, durationMs, pose, direction, easing)

    private fun scene(
        type: EffectType,
        startMs: Long,
        durationMs: Long,
        intensity: Float = 1f,
        color: Int = CYAN,
    ) = SceneEffectCue(type, startMs, durationMs, intensity, color)
}
