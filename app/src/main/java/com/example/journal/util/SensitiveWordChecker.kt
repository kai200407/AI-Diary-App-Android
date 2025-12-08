package com.example.journal.util

/**
 * 敏感词检测工具
 */
object SensitiveWordChecker {

    // 敏感词模式列表
    private val sensitivePatterns = listOf(
        // 银行卡号模式（16-19位数字）
        Regex("\\b\\d{16,19}\\b"),
        // 身份证号模式（18位）
        Regex("\\b\\d{17}[0-9Xx]\\b"),
        // 手机号模式
        Regex("\\b1[3-9]\\d{9}\\b"),
        // 密码相关关键词
        Regex("(?i)(password|密码|pwd|pin码|验证码|口令)\\s*[:：]?\\s*\\S+"),
        // 社保号模式
        Regex("\\b\\d{3}-\\d{2}-\\d{4}\\b"),
    )

    // 敏感关键词列表
    private val sensitiveKeywords = listOf(
        "银行卡号",
        "信用卡号",
        "身份证号",
        "社保号",
        "密码",
        "PIN码",
        "验证码",
        "登录密码",
        "支付密码",
        "私钥",
        "秘钥",
        "access_token",
        "api_key",
        "secret_key"
    )

    /**
     * 检查文本中是否包含敏感信息
     * @return 检测到的敏感词列表
     */
    fun check(text: String): List<String> {
        val detectedWarnings = mutableListOf<String>()

        // 检查敏感模式
        if (sensitivePatterns[0].containsMatchIn(text)) {
            detectedWarnings.add("可能包含银行卡号")
        }
        if (sensitivePatterns[1].containsMatchIn(text)) {
            detectedWarnings.add("可能包含身份证号")
        }
        if (sensitivePatterns[2].containsMatchIn(text)) {
            detectedWarnings.add("可能包含手机号")
        }
        if (sensitivePatterns[3].containsMatchIn(text)) {
            detectedWarnings.add("可能包含密码信息")
        }
        if (sensitivePatterns[4].containsMatchIn(text)) {
            detectedWarnings.add("可能包含社保号")
        }

        // 检查敏感关键词
        sensitiveKeywords.forEach { keyword ->
            if (text.contains(keyword, ignoreCase = true)) {
                detectedWarnings.add("包含敏感关键词: $keyword")
            }
        }

        return detectedWarnings.distinct()
    }

    /**
     * 检查文本是否包含任何敏感信息
     */
    fun containsSensitiveInfo(text: String): Boolean {
        return check(text).isNotEmpty()
    }

    /**
     * 获取隐私提示消息
     */
    fun getPrivacyWarningMessage(warnings: List<String>): String {
        if (warnings.isEmpty()) return ""

        return buildString {
            appendLine("⚠️ 隐私安全提醒")
            appendLine()
            appendLine("检测到您的笔记中可能包含敏感信息：")
            warnings.forEach { warning ->
                appendLine("• $warning")
            }
            appendLine()
            appendLine("建议不要在日记中记录敏感的个人信息，以保护您的隐私安全。")
        }
    }
}
