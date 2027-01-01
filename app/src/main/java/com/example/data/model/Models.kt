package com.example.data.model

enum class AppTab(val route: String) {
    HOME("home"),
    AUDIT("audit"),
    AGENT("agent"),
    REPORTS("reports")
}

enum class DiagnosticCategory(val labelEn: String, val labelHi: String) {
    HEALTH("Health", "हेल्थ"),
    DEPENDENCIES("Deps", "डिपेंडेंसी"),
    BUILD("Build", "बिल्ड"),
    SECURITY("Security", "सुरक्षा")
}

enum class Severity(val label: String, val penalty: Int, val sortOrder: Int) {
    CRITICAL("CRITICAL", 18, 0),
    HIGH("HIGH", 10, 1),
    WARN("WARN", 5, 2),
    INFO("INFO", 1, 3)
}

enum class AgentMode(
    val labelEn: String,
    val labelHi: String,
    val subtitleEn: String,
    val subtitleHi: String
) {
    BUILD("Build", "बनाएं", "Create complete features & modules", "पूरा software और module बनाएं"),
    UNDERSTAND("Understand", "समझें", "Trace architecture & dependencies", "architecture और code समझें"),
    TEST("Test", "परखें", "Design unit tests & edge cases", "unit tests और edge cases लिखें"),
    FIX("Fix", "सुधारें", "Patch build errors & vulnerabilities", "build errors और security ठीक करें")
}

enum class AppLanguage(val code: String, val displayLabel: String) {
    HINGLISH("hi", "हिं / EN"),
    ENGLISH("en", "EN")
}

enum class ThemeMode(val labelEn: String, val labelHi: String) {
    DARK("Dark IDE", "डार्क IDE"),
    LIGHT("Light", "लाइट"),
    SYSTEM("System", "सिस्टम")
}

data class SampleWorkspace(
    val id: String,
    val name: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val fileName: String,
    val code: String
)

data class AuditIssue(
    val id: Long = 0,
    val reportId: Long = 0,
    val ruleId: String,
    val category: DiagnosticCategory,
    val severity: Severity,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val lineNumber: Int,
    val snippet: String,
    val beforeFix: String,
    val afterFix: String,
    val isResolved: Boolean = false
)

data class AuditReport(
    val id: Long = 0,
    val projectName: String,
    val fileName: String,
    val sourceCode: String,
    val healthScore: Int,
    val healthCount: Int,
    val depsCount: Int,
    val buildCount: Int,
    val securityCount: Int,
    val linesScanned: Int,
    val createdAt: Long,
    val isSampleWorkspace: Boolean = false,
    val issues: List<AuditIssue> = emptyList()
)

data class AgentMessage(
    val id: Long = 0,
    val role: String, // "user" or "assistant"
    val mode: AgentMode,
    val text: String,
    val codeBlock: String? = null,
    val codeLanguage: String = "kotlin",
    val isPlaceholder: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class CodeAnalysisResult(
    val healthScore: Int,
    val linesScanned: Int,
    val issues: List<AuditIssue>
)
