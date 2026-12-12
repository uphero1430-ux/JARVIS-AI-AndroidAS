
package com.jarvis.ai

object JarvisCommandRouter {

    fun handle(command: String): String {

        val text = command.trim().lowercase()

        return when {

            text.contains("पीछे") ||
            text.contains("back") -> {

                if (JarvisAccessibilityService.goBack()) {
                    "जी, पीछे जा रहा हूँ।"
                } else {
                    "Back action अभी उपलब्ध नहीं है।"
                }
            }

            text.contains("होम") ||
            text.contains("home") -> {

                if (JarvisAccessibilityService.goHome()) {
                    "जी, Home Screen खोल रहा हूँ।"
                } else {
                    "Home action उपलब्ध नहीं है।"
                }
            }

            text.contains("दबाओ") ||
            text.contains("क्लिक") ||
            text.contains("click") -> {

                val target = text
                    .substringAfter("पर", "")
                    .substringBefore("दबाओ")
                    .substringBefore("क्लिक")
                    .substringBefore("click")
                    .trim()

                if (target.isBlank()) {
                    "बताइए स्क्रीन पर कौन सा बटन दबाना है।"
                } else if (
                    JarvisAccessibilityService.clickText(target)
                ) {
                    "जी, $target दबा दिया।"
                } else {
                    "$target बटन स्क्रीन पर नहीं मिला।"
                }
            }

            text.contains("लिखो") ||
            text.contains("टाइप") -> {

                val value = text
                    .substringBefore("लिखो")
                    .substringBefore("टाइप")
                    .replace("यहाँ", "")
                    .replace("इसमें", "")
                    .trim()

                if (value.isBlank()) {
                    "बताइए क्या लिखना है।"
                } else if (
                    JarvisAccessibilityService.typeText(value)
                ) {
                    "जी, लिख दिया।"
                } else {
                    "मुझे कोई Text Box नहीं मिला।"
                }
            }

            else -> {
                "मैं आपकी बात समझने की कोशिश कर रहा हूँ। यह काम अभी उपलब्ध नहीं है।"
            }
        }
    }
}
