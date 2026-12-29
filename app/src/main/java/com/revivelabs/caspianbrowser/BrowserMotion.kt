package com.revivelabs.caspianbrowser

import android.animation.ValueAnimator
import androidx.appcompat.app.AlertDialog
import android.view.View
import android.view.animation.PathInterpolator

/**
 * Small, shared motion primitives for lightweight native-View transitions.
 * Browser engine surfaces are never animated by this helper.
 */
object BrowserMotion {
    private const val ENTRANCE_DURATION_MS = 220L
    private val easing = PathInterpolator(0.2f, 0f, 0f, 1f)

    fun enter(view: View) {
        view.animate().cancel()
        if (!ValueAnimator.areAnimatorsEnabled()) {
            view.alpha = 1f
            view.scaleX = 1f
            view.scaleY = 1f
            return
        }

        view.alpha = 0f
        view.scaleX = 0.985f
        view.scaleY = 0.985f
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(ENTRANCE_DURATION_MS)
            .setInterpolator(easing)
            .withLayer()
            .start()
    }

    fun showDialog(dialog: AlertDialog): AlertDialog {
        dialog.show()
        dialog.window?.decorView?.let(::enter)
        return dialog
    }

    fun show(incoming: View, outgoing: View, animateIncoming: Boolean = true) {
        if (incoming === outgoing) return
        outgoing.animate().cancel()
        outgoing.visibility = View.GONE
        incoming.visibility = View.VISIBLE
        if (animateIncoming) enter(incoming) else {
            incoming.animate().cancel()
            incoming.alpha = 1f
            incoming.scaleX = 1f
            incoming.scaleY = 1f
        }
    }
}

fun AlertDialog.Builder.showWithMotion(): AlertDialog =
    BrowserMotion.showDialog(create())
