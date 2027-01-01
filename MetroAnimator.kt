package com.metro.tvlauncher

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

object MetroAnimator {

    private const val CAMERA_DISTANCE_SCALE = 8000f

    fun turnstileExit(container: ViewGroup, onComplete: () -> Unit) {
        val density = container.resources.displayMetrics.density
        val count = container.childCount
        if (count == 0) {
            onComplete()
            return
        }

        val set = AnimatorSet()
        val animators = mutableListOf<android.animation.Animator>()

        for (i in 0 until count) {
            val child = container.getChildAt(i)
            child.cameraDistance = CAMERA_DISTANCE_SCALE * density
            child.pivotX = 0f
            child.pivotY = child.height / 2f

            val rotateY = ObjectAnimator.ofFloat(child, View.ROTATION_Y, 0f, -75f)
            val alpha = ObjectAnimator.ofFloat(child, View.ALPHA, 1f, 0f)
            val delay = (i * 35L).coerceAtMost(280L)

            rotateY.startDelay = delay
            alpha.startDelay = delay
            rotateY.duration = 280L
            alpha.duration = 260L
            rotateY.interpolator = AccelerateInterpolator(1.5f)
            alpha.interpolator = AccelerateInterpolator()

            animators.add(rotateY)
            animators.add(alpha)
        }

        set.playTogether(animators)
        set.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                onComplete()
            }
        })
        set.start()
    }

    fun turnstileEnter(container: ViewGroup) {
        val density = container.resources.displayMetrics.density
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i)
            child.cameraDistance = CAMERA_DISTANCE_SCALE * density
            child.pivotX = 0f
            child.pivotY = child.height / 2f
            child.rotationY = 70f
            child.alpha = 0f

            val delay = (i * 40L).coerceAtMost(320L)
            child.animate()
                .rotationY(0f)
                .alpha(1f)
                .setStartDelay(delay)
                .setDuration(360L)
                .setInterpolator(DecelerateInterpolator(2.0f))
                .start()
        }
    }

    fun applyTilePressEffect(view: View, onAction: () -> Unit) {
        view.pivotX = view.width / 2f
        view.pivotY = view.height / 2f
        view.animate()
            .scaleX(0.93f)
            .scaleY(0.93f)
            .rotationY(-4f)
            .setDuration(90L)
            .withEndAction {
                view.animate()
                    .scaleX(1.06f)
                    .scaleY(1.06f)
                    .rotationY(0f)
                    .setDuration(140L)
                    .setInterpolator(OvershootInterpolator(1.2f))
                    .withEndAction { onAction() }
                    .start()
            }
            .start()
    }

    fun flipLiveTile(front: View, back: View) {
        val density = front.resources.displayMetrics.density
        front.cameraDistance = CAMERA_DISTANCE_SCALE * density
        back.cameraDistance = CAMERA_DISTANCE_SCALE * density

        val showingFront = front.visibility == View.VISIBLE
        val outView = if (showingFront) front else back
        val inView = if (showingFront) back else front

        outView.animate()
            .rotationX(90f)
            .setDuration(250L)
            .setInterpolator(AccelerateInterpolator())
            .withEndAction {
                outView.visibility = View.GONE
                outView.rotationX = 0f
                inView.rotationX = -90f
                inView.visibility = View.VISIBLE
                inView.animate()
                    .rotationX(0f)
                    .setDuration(300L)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
            .start()
    }
}
