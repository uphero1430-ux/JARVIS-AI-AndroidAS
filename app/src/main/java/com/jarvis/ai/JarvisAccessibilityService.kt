package com.jarvis.ai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Screen events received here
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    companion object {

        private var instance: JarvisAccessibilityService? = null

        fun clickText(text: String): Boolean {
            val service = instance ?: return false
            val root = service.rootInActiveWindow ?: return false

            val nodes = root.findAccessibilityNodeInfosByText(text)

            for (node in nodes) {
                var target: AccessibilityNodeInfo? = node

                while (target != null) {
                    if (target.isClickable) {
                        return target.performAction(
                            AccessibilityNodeInfo.ACTION_CLICK
                        )
                    }
                    target = target.parent
                }
            }

            return false
        }

        fun typeText(text: String): Boolean {
            val service = instance ?: return false
            val root = service.rootInActiveWindow ?: return false

            val node = root.findFocus(
                AccessibilityNodeInfo.FOCUS_INPUT
            ) ?: return false

            val arguments = android.os.Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    text
                )
            }

            return node.performAction(
                AccessibilityNodeInfo.ACTION_SET_TEXT,
                arguments
            )
        }

        fun goBack(): Boolean {
            return instance?.performGlobalAction(
                GLOBAL_ACTION_BACK
            ) ?: false
        }

        fun goHome(): Boolean {
            return instance?.performGlobalAction(
                GLOBAL_ACTION_HOME
            ) ?: false
        }
    }
}
