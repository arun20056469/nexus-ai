package com.nexusai.app.data

/**
 * Offline fallback so the assistant always has something useful to show,
 * even before the backend is deployed or while the phone is offline.
 */
object SampleData {

    private val items = listOf(
        Recommendation(
            id = "ai-transformer-overview",
            title = "Transformer architecture — overview",
            description = "Attention mechanisms, encoder-decoder design and why transformers replaced recurrent models for most sequence tasks.",
            domain = "AI",
            subdomain = "Transformers",
            difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Transformer_(deep_learning_architecture)",
            relevanceScore = 0.92,
        ),
        Recommendation(
            id = "ai-rag-research",
            title = "Retrieval-augmented generation — research",
            description = "How retrieval improves grounding, reduces hallucination and enables private knowledge bases for LLMs.",
            domain = "AI",
            subdomain = "RAG",
            difficulty = "intermediate",
            sourceType = "research",
            url = "https://arxiv.org/search/?query=retrieval%20augmented%20generation&searchtype=all",
            relevanceScore = 0.90,
        ),
        Recommendation(
            id = "ai-agents-projects",
            title = "AI agents — open-source projects",
            description = "Explore agent frameworks, tool calling, planning loops and multi-agent orchestration on GitHub.",
            domain = "AI",
            subdomain = "Agents",
            difficulty = "intermediate",
            sourceType = "repository",
            url = "https://github.com/topics/ai-agents",
            relevanceScore = 0.88,
        ),
        Recommendation(
            id = "semi-vlsi-overview",
            title = "VLSI — overview and fundamentals",
            description = "Very-large-scale integration: from transistor-level design to modern chip floorplanning and verification.",
            domain = "Semiconductor",
            subdomain = "VLSI",
            difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Very-large-scale_integration",
            relevanceScore = 0.87,
        ),
        Recommendation(
            id = "semi-verilog-tutorials",
            title = "Verilog — video tutorials",
            description = "RTL design walkthroughs covering modules, always blocks, testbenches and synthesis-friendly coding.",
            domain = "Semiconductor",
            subdomain = "RTL",
            difficulty = "mixed",
            sourceType = "tutorial",
            url = "https://www.youtube.com/results?search_query=verilog%20tutorial",
            relevanceScore = 0.85,
        ),
        Recommendation(
            id = "semi-sta-research",
            title = "Static timing analysis — research",
            description = "Setup/hold analysis, clock domains and timing closure techniques used in ASIC sign-off.",
            domain = "Semiconductor",
            subdomain = "STA",
            difficulty = "advanced",
            sourceType = "research",
            url = "https://arxiv.org/search/?query=static%20timing%20analysis&searchtype=all",
            relevanceScore = 0.84,
        ),
        Recommendation(
            id = "se-system-design",
            title = "System design — overview",
            description = "Scalability, caching, load balancing, databases and trade-offs behind large distributed systems.",
            domain = "Software Engineering",
            subdomain = "Architecture",
            difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Systems_design",
            relevanceScore = 0.86,
        ),
        Recommendation(
            id = "se-rust-projects",
            title = "Rust — open-source projects",
            description = "Memory-safe systems programming: async runtimes, embedded tooling and high-performance services.",
            domain = "Software Engineering",
            subdomain = "Languages",
            difficulty = "advanced",
            sourceType = "repository",
            url = "https://github.com/topics/rust",
            relevanceScore = 0.83,
        ),
        Recommendation(
            id = "cyber-owasp-overview",
            title = "OWASP — application security",
            description = "The OWASP Top 10, secure coding practices and practical web application hardening.",
            domain = "Cybersecurity",
            subdomain = "AppSec",
            difficulty = "beginner",
            sourceType = "reference",
            url = "https://owasp.org/www-project-top-ten/",
            relevanceScore = 0.82,
        ),
        Recommendation(
            id = "data-kafka-overview",
            title = "Apache Kafka — overview",
            description = "Event streaming, partitions, consumer groups and building reliable data pipelines at scale.",
            domain = "Data Engineering",
            subdomain = "Streaming",
            difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Apache_Kafka",
            relevanceScore = 0.81,
        ),
    )

    fun forPackage(packageName: String): List<Recommendation> {
        val preferredDomain = when {
            packageName.contains("chrome") -> "Software Engineering"
            packageName.contains("github") -> "Software Engineering"
            packageName.contains("linkedin") -> "Software Engineering"
            packageName.contains("reddit") -> "Semiconductor"
            packageName.contains("whatsapp") -> "Cybersecurity"
            else -> "AI"
        }
        val preferred = items.filter { it.domain == preferredDomain }
        val rest = items.filter { it.domain != preferredDomain }
        return (preferred + rest).distinctBy { it.id }.take(10)
    }
}
