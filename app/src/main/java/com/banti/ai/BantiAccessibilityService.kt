
package com.banti.ai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
import android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD

class BantiAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Screen events will be handled here.
    }

    override fun onInterrupt() {
        // Stop current accessibility operation.
    }

    fun scrollDown(): Boolean {
        return scrollScreen(ACTION_SCROLL_FORWARD)
    }

    fun scrollUp(): Boolean {
        return scrollScreen(ACTION_SCROLL_BACKWARD)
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

    fun goBack() {
        performGlobalAction(GLOBAL_ACTION_BACK)
    }
}
