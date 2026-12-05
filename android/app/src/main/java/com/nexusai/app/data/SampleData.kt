package com.nexusai.app.data

/**
 * Offline fallback so the assistant always has something useful to show.
 * All resources are free/public (Wikipedia, arXiv, GitHub, official docs, YouTube).
 */
object SampleData {

    private val items = listOf(
        // AI - Beginner
        Recommendation(
            id = "ai-transformer-overview",
            title = "Transformer architecture - fundamentals",
            description = "Attention, encoder-decoder structure, and why transformers power modern LLMs.",
            domain = "AI", subdomain = "Transformers", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Transformer_(deep_learning_architecture)",
            relevanceScore = 0.95,
        ),
        Recommendation(
            id = "ai-prompt-engineering",
            title = "Prompt engineering - practical guide",
            description = "Prompt patterns, few-shot prompting, and how to get reliable outputs from LLMs.",
            domain = "AI", subdomain = "Prompting", difficulty = "beginner",
            sourceType = "tutorial",
            url = "https://www.youtube.com/results?search_query=prompt+engineering+tutorial+beginners",
            relevanceScore = 0.91,
        ),
        Recommendation(
            id = "ai-llm-basics",
            title = "Large language models - overview",
            description = "How LLMs are trained, tokenized, and used for real applications.",
            domain = "AI", subdomain = "LLMs", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Large_language_model",
            relevanceScore = 0.93,
        ),

        // AI - Intermediate
        Recommendation(
            id = "ai-rag-research",
            title = "Retrieval-augmented generation (RAG)",
            description = "Ground LLM answers with your own documents using retrieval + generation.",
            domain = "AI", subdomain = "RAG", difficulty = "intermediate",
            sourceType = "research",
            url = "https://arxiv.org/search/?query=retrieval+augmented+generation&searchtype=all",
            relevanceScore = 0.94,
        ),
        Recommendation(
            id = "ai-agents-projects",
            title = "AI agents - open-source projects",
            description = "Tool-using agents, planning loops, and multi-agent frameworks on GitHub.",
            domain = "AI", subdomain = "Agents", difficulty = "intermediate",
            sourceType = "repository",
            url = "https://github.com/topics/ai-agents",
            relevanceScore = 0.92,
        ),
        Recommendation(
            id = "ai-vector-db",
            title = "Vector databases - how semantic search works",
            description = "Embeddings, similarity search, and indexing for RAG and recommendation systems.",
            domain = "AI", subdomain = "Vector search", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Vector_database",
            relevanceScore = 0.89,
        ),
        Recommendation(
            id = "ai-finetuning",
            title = "Fine-tuning LLMs - hands-on projects",
            description = "LoRA/QLoRA, instruction tuning, and practical fine-tuning repos.",
            domain = "AI", subdomain = "Training", difficulty = "intermediate",
            sourceType = "repository",
            url = "https://github.com/topics/fine-tuning",
            relevanceScore = 0.90,
        ),

        // AI - Advanced
        Recommendation(
            id = "ai-moe",
            title = "Mixture of Experts (MoE) - advanced LLM scaling",
            description = "Sparse expert routing, efficiency trade-offs, and modern MoE architectures.",
            domain = "AI", subdomain = "LLMs", difficulty = "advanced",
            sourceType = "research",
            url = "https://arxiv.org/search/?query=mixture+of+experts+large+language+model&searchtype=all",
            relevanceScore = 0.88,
        ),
        Recommendation(
            id = "ai-diffusion",
            title = "Diffusion models - deep dive",
            description = "Forward/reverse diffusion, denoising, and image/video generation foundations.",
            domain = "AI", subdomain = "Generative AI", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Diffusion_model",
            relevanceScore = 0.87,
        ),
        Recommendation(
            id = "ai-rlhf",
            title = "RLHF and alignment - advanced training",
            description = "Reinforcement learning from human feedback and preference optimization.",
            domain = "AI", subdomain = "Alignment", difficulty = "advanced",
            sourceType = "research",
            url = "https://arxiv.org/search/?query=reinforcement+learning+from+human+feedback&searchtype=all",
            relevanceScore = 0.86,
        ),

        // Software Engineering - Beginner/Intermediate
        Recommendation(
            id = "se-system-design",
            title = "System design - core concepts",
            description = "Scalability, caching, load balancing, queues, and database trade-offs.",
            domain = "Software Engineering", subdomain = "Architecture", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://github.com/donnemartin/system-design-primer",
            relevanceScore = 0.96,
        ),
        Recommendation(
            id = "se-dsa-patterns",
            title = "Data structures & algorithms patterns",
            description = "Common interview and problem-solving patterns with practice resources.",
            domain = "Software Engineering", subdomain = "DSA", difficulty = "intermediate",
            sourceType = "repository",
            url = "https://github.com/topics/data-structures-algorithms",
            relevanceScore = 0.90,
        ),
        Recommendation(
            id = "se-api-design",
            title = "API design best practices",
            description = "REST conventions, versioning, pagination, and error handling.",
            domain = "Software Engineering", subdomain = "APIs", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/API",
            relevanceScore = 0.84,
        ),
        Recommendation(
            id = "se-microservices",
            title = "Microservices architecture",
            description = "Service boundaries, communication patterns, and when not to use microservices.",
            domain = "Software Engineering", subdomain = "Architecture", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Microservices",
            relevanceScore = 0.88,
        ),
        Recommendation(
            id = "se-distributed-systems",
            title = "Distributed systems - advanced concepts",
            description = "Consensus, replication, CAP trade-offs, and fault tolerance.",
            domain = "Software Engineering", subdomain = "Distributed systems", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Distributed_computing",
            relevanceScore = 0.87,
        ),
        Recommendation(
            id = "se-rust-projects",
            title = "Rust - systems programming projects",
            description = "Memory-safe performance: async, CLI tools, and embedded Rust repos.",
            domain = "Software Engineering", subdomain = "Languages", difficulty = "advanced",
            sourceType = "repository",
            url = "https://github.com/topics/rust",
            relevanceScore = 0.85,
        ),

        // Semiconductor - Beginner
        Recommendation(
            id = "semi-vlsi-overview",
            title = "VLSI design - fundamentals",
            description = "From transistors to chip layout: the VLSI design flow explained.",
            domain = "Semiconductor", subdomain = "VLSI", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Very_Large_Scale_Integration",
            relevanceScore = 0.92,
        ),
        Recommendation(
            id = "semi-verilog-basics",
            title = "Verilog HDL - beginner tutorials",
            description = "Modules, always blocks, testbenches, and RTL coding basics.",
            domain = "Semiconductor", subdomain = "RTL", difficulty = "beginner",
            sourceType = "tutorial",
            url = "https://www.youtube.com/results?search_query=verilog+tutorial+for+beginners",
            relevanceScore = 0.91,
        ),
        Recommendation(
            id = "semi-digital-electronics",
            title = "Digital electronics - core concepts",
            description = "Logic gates, flip-flops, FSMs, and combinational/sequential circuits.",
            domain = "Semiconductor", subdomain = "Digital design", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Digital_electronics",
            relevanceScore = 0.90,
        ),

        // Semiconductor - Intermediate
        Recommendation(
            id = "semi-systemverilog",
            title = "SystemVerilog for verification",
            description = "Assertions, interfaces, and verification concepts beyond basic Verilog.",
            domain = "Semiconductor", subdomain = "Verification", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/SystemVerilog",
            relevanceScore = 0.88,
        ),
        Recommendation(
            id = "semi-fpga-projects",
            title = "FPGA projects - open source",
            description = "Hands-on FPGA designs, RISC-V cores, and HDL projects on GitHub.",
            domain = "Semiconductor", subdomain = "FPGA", difficulty = "intermediate",
            sourceType = "repository",
            url = "https://github.com/topics/fpga",
            relevanceScore = 0.89,
        ),
        Recommendation(
            id = "semi-riscv",
            title = "RISC-V architecture - learn and build",
            description = "Open ISA fundamentals, cores, and the RISC-V ecosystem.",
            domain = "Semiconductor", subdomain = "Architecture", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/RISC-V",
            relevanceScore = 0.87,
        ),

        // Semiconductor - Advanced
        Recommendation(
            id = "semi-sta-research",
            title = "Static timing analysis (STA) - advanced",
            description = "Setup/hold checks, clock skew, timing closure, and sign-off concepts.",
            domain = "Semiconductor", subdomain = "STA", difficulty = "advanced",
            sourceType = "research",
            url = "https://arxiv.org/search/?query=static+timing+analysis+VLSI&searchtype=all",
            relevanceScore = 0.86,
        ),
        Recommendation(
            id = "semi-asic-flow",
            title = "ASIC design flow - RTL to GDSII",
            description = "Synthesis, floorplanning, place & route, and physical verification.",
            domain = "Semiconductor", subdomain = "ASIC", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Application-specific_integrated_circuit",
            relevanceScore = 0.85,
        ),
        Recommendation(
            id = "semi-uvm",
            title = "UVM verification - advanced methodology",
            description = "Universal Verification Methodology for complex chip verification.",
            domain = "Semiconductor", subdomain = "Verification", difficulty = "advanced",
            sourceType = "tutorial",
            url = "https://www.youtube.com/results?search_query=UVM+verification+tutorial+advanced",
            relevanceScore = 0.84,
        ),

        // Cybersecurity
        Recommendation(
            id = "cyber-owasp-top10",
            title = "OWASP Top 10 - web security essentials",
            description = "The most critical web application security risks and how to prevent them.",
            domain = "Cybersecurity", subdomain = "AppSec", difficulty = "beginner",
            sourceType = "reference",
            url = "https://owasp.org/www-project-top-ten/",
            relevanceScore = 0.92,
        ),
        Recommendation(
            id = "cyber-pentesting",
            title = "Penetration testing - learning path",
            description = "Ethical hacking workflow, tools, and practice labs.",
            domain = "Cybersecurity", subdomain = "Offensive", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Penetration_test",
            relevanceScore = 0.88,
        ),
        Recommendation(
            id = "cyber-zero-trust",
            title = "Zero trust security - advanced architecture",
            description = "Never trust, always verify: modern enterprise security model.",
            domain = "Cybersecurity", subdomain = "Architecture", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Zero_trust_security_model",
            relevanceScore = 0.86,
        ),

        // Data Engineering
        Recommendation(
            id = "data-pipelines",
            title = "Data pipelines - beginner guide",
            description = "Batch vs streaming, orchestration, and reliable data movement.",
            domain = "Data Engineering", subdomain = "Pipelines", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Data_pipeline",
            relevanceScore = 0.87,
        ),
        Recommendation(
            id = "data-kafka-overview",
            title = "Apache Kafka - event streaming",
            description = "Topics, partitions, consumer groups, and real-time data pipelines.",
            domain = "Data Engineering", subdomain = "Streaming", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Apache_Kafka",
            relevanceScore = 0.89,
        ),
        Recommendation(
            id = "data-spark-advanced",
            title = "Apache Spark - large-scale data processing",
            description = "Distributed batch/stream processing and performance tuning concepts.",
            domain = "Data Engineering", subdomain = "Big data", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Apache_Spark",
            relevanceScore = 0.85,
        ),

        // Embedded Systems
        Recommendation(
            id = "embedded-basics",
            title = "Embedded systems - fundamentals",
            description = "Microcontrollers, firmware, peripherals, and real-world constraints.",
            domain = "Embedded Systems", subdomain = "Firmware", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Embedded_system",
            relevanceScore = 0.88,
        ),
        Recommendation(
            id = "embedded-rtos",
            title = "RTOS - real-time operating systems",
            description = "Scheduling, interrupts, determinism, and real-time design patterns.",
            domain = "Embedded Systems", subdomain = "RTOS", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Real-time_operating_system",
            relevanceScore = 0.86,
        ),
        Recommendation(
            id = "embedded-robotics",
            title = "Robotics - projects and concepts",
            description = "Sensors, control, and open-source robotics projects.",
            domain = "Embedded Systems", subdomain = "Robotics", difficulty = "intermediate",
            sourceType = "repository",
            url = "https://github.com/topics/robotics",
            relevanceScore = 0.84,
        ),

        // Cloud & DevOps
        Recommendation(
            id = "cloud-devops-basics",
            title = "DevOps - fundamentals",
            description = "CI/CD, automation, observability, and delivery culture.",
            domain = "Cloud & DevOps", subdomain = "DevOps", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/DevOps",
            relevanceScore = 0.87,
        ),
        Recommendation(
            id = "cloud-kubernetes",
            title = "Kubernetes - container orchestration",
            description = "Pods, services, deployments, and production cluster basics.",
            domain = "Cloud & DevOps", subdomain = "Cloud native", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Kubernetes",
            relevanceScore = 0.90,
        ),
        Recommendation(
            id = "cloud-iac-advanced",
            title = "Infrastructure as Code - advanced patterns",
            description = "Terraform/modules, GitOps, drift detection, and scalable IaC.",
            domain = "Cloud & DevOps", subdomain = "IaC", difficulty = "advanced",
            sourceType = "repository",
            url = "https://github.com/topics/infrastructure-as-code",
            relevanceScore = 0.85,
        ),

        // Tech History / Historical events
        Recommendation(
            id = "history-ai-milestones",
            title = "History of artificial intelligence - key milestones",
            description = "From early symbolic AI to deep learning and modern LLMs: major events and breakthroughs.",
            domain = "Tech History", subdomain = "AI history", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/History_of_artificial_intelligence",
            relevanceScore = 0.93,
        ),
        Recommendation(
            id = "history-computing",
            title = "History of computing hardware",
            description = "Vacuum tubes to transistors to microprocessors: the events that shaped modern computers.",
            domain = "Tech History", subdomain = "Computing", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/History_of_computing_hardware",
            relevanceScore = 0.92,
        ),
        Recommendation(
            id = "history-semiconductor",
            title = "Semiconductor industry history",
            description = "The transistor invention, Moore's law, and the rise of modern chip manufacturing.",
            domain = "Tech History", subdomain = "Semiconductor", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Semiconductor_industry",
            relevanceScore = 0.91,
        ),
        Recommendation(
            id = "history-internet",
            title = "History of the Internet - key events",
            description = "ARPANET, TCP/IP, the web, and the milestones that built today's internet.",
            domain = "Tech History", subdomain = "Internet", difficulty = "beginner",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/History_of_the_Internet",
            relevanceScore = 0.92,
        ),
        Recommendation(
            id = "history-open-source",
            title = "History of free and open-source software",
            description = "GNU, Linux, and the open-source movement that powers modern software.",
            domain = "Tech History", subdomain = "Software", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/History_of_free_and_open-source_software",
            relevanceScore = 0.90,
        ),
        Recommendation(
            id = "history-microprocessor",
            title = "Microprocessor timeline - from 4004 to modern CPUs",
            description = "Key processor launches and architectural shifts that changed computing.",
            domain = "Tech History", subdomain = "Hardware", difficulty = "intermediate",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Microprocessor_chronology",
            relevanceScore = 0.89,
        ),
        Recommendation(
            id = "history-deep-learning",
            title = "Deep learning breakthroughs - historical timeline",
            description = "Backpropagation, AlexNet, transformers, and the events behind the AI boom.",
            domain = "Tech History", subdomain = "AI history", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Deep_learning",
            relevanceScore = 0.90,
        ),
        Recommendation(
            id = "history-vlsi-moores-law",
            title = "Moore's law and VLSI scaling history",
            description = "How transistor scaling shaped chip design, economics, and modern semiconductor limits.",
            domain = "Tech History", subdomain = "Semiconductor", difficulty = "advanced",
            sourceType = "reference",
            url = "https://en.wikipedia.org/wiki/Moore%27s_law",
            relevanceScore = 0.88,
        ),
    )

    fun recommend(
        packageName: String = "",
        domains: List<String> = emptyList(),
        difficulty: String = "mixed",
        limit: Int = 10,
    ): List<Recommendation> {
        val preferredDomain = domainForPackage(packageName)
        val domainFiltered = if (domains.isEmpty()) items else items.filter { it.domain in domains }
        val pool = if (domainFiltered.isNotEmpty()) domainFiltered else items

        val difficultyFiltered = when (difficulty.lowercase()) {
            "beginner" -> pool.filter { it.difficulty == "beginner" }
            "intermediate" -> pool.filter { it.difficulty == "intermediate" }
            "advanced" -> pool.filter { it.difficulty == "advanced" }
            else -> pool
        }
        val effective = if (difficultyFiltered.isNotEmpty()) difficultyFiltered else pool

        val preferred = effective.filter { it.domain == preferredDomain }
        val rest = effective.filter { it.domain != preferredDomain }
        return (preferred + rest).distinctBy { it.id }.take(limit)
    }

    fun forPackage(packageName: String): List<Recommendation> = recommend(packageName = packageName, limit = 10)

    fun all(): List<Recommendation> = items

    private fun domainForPackage(packageName: String): String = when {
        packageName.contains("chrome") -> "Software Engineering"
        packageName.contains("github") -> "Software Engineering"
        packageName.contains("linkedin") -> "Software Engineering"
        packageName.contains("reddit") -> "Semiconductor"
        packageName.contains("whatsapp") -> "Cybersecurity"
        packageName.contains("youtube") -> "AI"
        packageName.contains("instagram") -> "AI"
        else -> "AI"
    }
}
