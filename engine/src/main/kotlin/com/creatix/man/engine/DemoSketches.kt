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

    private fun walker() = SketchDefinition(
        id = "walker",
        name = "THE WALKER",
        description = "CREATIX'MAN traverse tranquillement l'écran, inspecte les environs et te salue.",
        category = "Classiques",
        version = 1,
        minAppVersion = 1,
        tracks = listOf(
            ActorTrack(
                actorId = "creatix",
                actions = listOf(
                    CreatixAction.Spawn(-0.10f, 0.78f, colorArgb = CYAN),
                    CreatixAction.Move(0.34f, 0.78f, 2_400L, Pose.WALK, easing = Easing.EASE_IN_OUT),
                    CreatixAction.LookAround(1_400L),
                    CreatixAction.Move(0.72f, 0.78f, 1_900L, Pose.WALK),
                    CreatixAction.HoldPose(Pose.WAVE, 1_100L),
                    CreatixAction.PlaySound("hello"),
                    CreatixAction.Despawn(1.12f, 0.78f, 1_400L, Easing.EASE_IN),
                ),
            ),
        ),
    )

    private fun fall() = SketchDefinition(
        id = "fall",
        name = "THE FALL",
        description = "Il tombe du haut de l'écran, vérifie que personne n'a rien vu, puis repart.",
        category = "Cascades",
        version = 1,
        minAppVersion = 1,
        tracks = listOf(
            ActorTrack(
                actorId = "creatix",
                actions = listOf(
                    CreatixAction.Spawn(0.56f, -0.12f, colorArgb = CYAN),
                    CreatixAction.Move(0.56f, 0.78f, 1_350L, Pose.FALL, easing = Easing.BOUNCE),
                    CreatixAction.PlaySound("impact"),
                    CreatixAction.Effect(EffectType.IMPACT, 500L, 1.2f),
                    CreatixAction.HoldPose(Pose.GET_UP, 1_100L),
                    CreatixAction.LookAround(1_000L),
                    CreatixAction.Move(0.88f, 0.78f, 900L, Pose.RUN, easing = Easing.EASE_IN),
                    CreatixAction.Despawn(1.12f, 0.78f, 550L),
                ),
            ),
        ),
    )

    private fun windowsPanic() = SketchDefinition(
        id = "windows-panic",
        name = "WINDOWS PANIC",
        description = "De fausses petites fenêtres rétro envahissent la scène — avec une sortie de secours bien visible.",
        category = "Rétro PC",
        version = 1,
        minAppVersion = 1,
        tracks = listOf(
            ActorTrack(
                actorId = "creatix",
                actions = listOf(
                    CreatixAction.Spawn(0.08f, 0.78f, colorArgb = CYAN),
                    CreatixAction.Move(0.42f, 0.78f, 1_450L, Pose.WALK),
                    CreatixAction.HoldPose(Pose.USE_OBJECT, 650L),
                    CreatixAction.PlaySound("retro_error"),
                    CreatixAction.Effect(EffectType.RETRO_WINDOW, 3_200L),
                    CreatixAction.LookAround(800L),
                    CreatixAction.Move(-0.12f, 0.78f, 1_100L, Pose.RUN, easing = Easing.EASE_IN),
                    CreatixAction.Despawn(-0.18f, 0.78f, 300L),
                ),
            ),
        ),
    )

    private fun pixelAttack() = SketchDefinition(
        id = "pixel-attack",
        name = "PIXEL ATTACK",
        description = "Un nuage de pixels incontrôlables poursuit CREATIX'MAN pendant sa pause.",
        category = "Effets",
        version = 1,
        minAppVersion = 1,
        tracks = listOf(
            ActorTrack(
                actorId = "creatix",
                actions = listOf(
                    CreatixAction.Spawn(0.18f, 0.78f, colorArgb = LIME),
                    CreatixAction.Move(0.48f, 0.78f, 1_250L, Pose.WALK),
                    CreatixAction.Effect(EffectType.PIXEL_BURST, 2_600L, 1.3f),
                    CreatixAction.PlaySound("pixel"),
                    CreatixAction.HoldPose(Pose.RUN, 400L),
                    CreatixAction.Effect(EffectType.SCREEN_GLITCH, 850L, 0.75f),
                    CreatixAction.Despawn(1.15f, 0.78f, 1_050L),
                ),
            ),
        ),
    )

    private fun climber() = SketchDefinition(
        id = "climber",
        name = "THE CLIMBER",
        description = "Il s'accroche à une corde pixelisée et escalade tout le bord de l'écran.",
        category = "Cascades",
        version = 1,
        minAppVersion = 1,
        tracks = listOf(
            ActorTrack(
                actorId = "creatix",
                actions = listOf(
                    CreatixAction.Spawn(0.08f, 1.05f, colorArgb = CYAN),
                    CreatixAction.Effect(EffectType.ROPE, 5_200L),
                    CreatixAction.Move(0.08f, 0.18f, 4_100L, Pose.CLIMB, easing = Easing.EASE_IN_OUT),
                    CreatixAction.HoldPose(Pose.WAVE, 850L),
                    CreatixAction.Despawn(0.08f, -0.15f, 850L),
                ),
            ),
        ),
    )

    private fun versus() = SketchDefinition(
        id = "versus",
        name = "CREATIX'MAN VS CREATIX'MAN",
        description = "Deux CREATIX'MAN se disputent un pixel avant de faire la paix.",
        category = "Duo",
        version = 1,
        minAppVersion = 1,
        tracks = listOf(
            ActorTrack(
                actorId = "cyan",
                actions = listOf(
                    CreatixAction.Spawn(-0.12f, 0.78f, colorArgb = CYAN),
                    CreatixAction.Move(0.38f, 0.78f, 1_700L, Pose.RUN),
                    CreatixAction.LookAround(650L),
                    CreatixAction.HoldPose(Pose.USE_OBJECT, 1_100L),
                    CreatixAction.Effect(EffectType.PIXEL_BURST, 850L),
                    CreatixAction.HoldPose(Pose.WAVE, 1_100L),
                    CreatixAction.Despawn(-0.15f, 0.78f, 1_200L),
                ),
            ),
            ActorTrack(
                actorId = "magenta",
                actions = listOf(
                    CreatixAction.Spawn(1.12f, 0.78f, colorArgb = MAGENTA),
                    CreatixAction.Move(0.62f, 0.78f, 1_700L, Pose.RUN),
                    CreatixAction.LookAround(650L),
                    CreatixAction.HoldPose(Pose.USE_OBJECT, 1_100L),
                    CreatixAction.Effect(EffectType.PIXEL_BURST, 850L),
                    CreatixAction.HoldPose(Pose.WAVE, 1_100L),
                    CreatixAction.Despawn(1.15f, 0.78f, 1_200L),
                ),
            ),
        ),
    )
}
