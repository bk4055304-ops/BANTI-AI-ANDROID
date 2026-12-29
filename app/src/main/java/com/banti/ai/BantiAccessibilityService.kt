
package com.banti.ai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class BantiAccessibilityService : AccessibilityService() {

    companion object {
        var instance: BantiAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Accessibility events
    }

    override fun onInterrupt() {
        // Service interrupted
    }

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    fun goBack(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    fun goHome(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }

    fun scrollDown(): Boolean {
        return scrollScreen(
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        )
    }

    fun scrollUp(): Boolean {
        return scrollScreen(
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        )
    }

    private fun scrollScreen(action: Int): Boolean {
        val root = rootInActiveWindow ?: return false

        return try {
            findScrollableNode(root, action)
        } finally {
            root.recycle()
        }
    }

    private fun findScrollableNode(
        node: AccessibilityNodeInfo,
        action: Int
    ): Boolean {

        if (node.isScrollable && node.performAction(action)) {
            return true
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue

            val success = try {
                findScrollableNode(child, action)
            } finally {
                child.recycle()
            }

            if (success) return true
        }

        return false
    }
}
