package com.creatix.man.share

import android.content.Context
import android.content.Intent
import com.creatix.man.BuildConfig
import com.creatix.man.data.AnimationItem

object ShareLinkBuilder {
    private val validId = Regex("[a-z0-9][a-z0-9-]{0,47}")

    fun build(animationId: String, baseUrl: String = BuildConfig.SHARE_BASE_URL): String {
        require(validId.matches(animationId)) { "Invalid animation id" }
        return "${baseUrl.trimEnd('/')}/$animationId"
    }
}

object ShareManager {
    fun share(context: Context, animation: AnimationItem) {
        val link = ShareLinkBuilder.build(animation.sketch.id)
        val message = buildString {
            append("👾 Un CREATIX'MAN vient de t'être envoyé : ")
            append(animation.sketch.name)
            append("\n\n")
            append(link)
            append("\n\nPetit. Rétro. Imprévisible. Inoffensif.")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Un CREATIX'MAN pour toi 👾")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(intent, "Partager ce CREATIX'MAN"))
    }
}
