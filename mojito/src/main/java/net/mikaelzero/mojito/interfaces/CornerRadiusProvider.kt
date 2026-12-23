package net.mikaelzero.mojito.interfaces

/**
 * Implemented by source thumbnail views that expose their visual corner radius
 * for seamless rounded-to-fullscreen image viewer transitions.
 */
interface CornerRadiusProvider {
    fun getTransitionCornerRadiusPx(): Float
}
