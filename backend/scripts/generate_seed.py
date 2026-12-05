"""Generate a curated 200-item technical seed dataset.

Each topic produces four real, working discovery resources:
  - a Wikipedia overview
  - a GitHub topic page
  - an arXiv search
  - a YouTube tutorial search

This keeps the MVP dataset small, honest and reproducible. Replace with
source-specific ingestion (arXiv API, GitHub API, RSS) in later phases.
"""

from __future__ import annotations

import json
import re
from datetime import datetime, timedelta
from pathlib import Path
from urllib.parse import quote

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "data" / "content_seed.json"

# (domain, subdomain, display topic, wikipedia slug)
TOPICS: list[tuple[str, str, str, str]] = [
    # AI
    ("AI", "Transformers", "Transformer architecture", "Transformer_(deep_learning_architecture)"),
    ("AI", "LLMs", "Large language models", "Large_language_model"),
    ("AI", "RAG", "Retrieval-augmented generation", "Retrieval-augmented_generation"),
    ("AI", "Agents", "AI agents", "Intelligent_agent"),
    ("AI", "LLMs", "Mixture of experts", "Mixture_of_experts"),
    ("AI", "Training", "Fine-tuning machine learning models", "Fine-tuning_(machine_learning)"),
    ("AI", "Prompting", "Prompt engineering", "Prompt_engineering"),
    ("AI", "Vector search", "Vector databases", "Vector_database"),
    ("AI", "Reinforcement learning", "Reinforcement learning", "Reinforcement_learning"),
    ("AI", "Generative AI", "Diffusion models", "Diffusion_model"),
    # Software Engineering
    ("Software Engineering", "Architecture", "System design", "Systems_design"),
    ("Software Engineering", "Architecture", "Microservices", "Microservices"),
    ("Software Engineering", "Distributed systems", "Distributed computing", "Distributed_computing"),
    ("Software Engineering", "Languages", "Rust programming language", "Rust_(programming_language)"),
    ("Software Engineering", "Cloud native", "Kubernetes", "Kubernetes"),
    ("Software Engineering", "Containers", "Docker", "Docker_(software)"),
    ("Software Engineering", "APIs", "API design", "API"),
    ("Software Engineering", "Messaging", "Message queues", "Message_queue"),
    ("Software Engineering", "Architecture", "Domain-driven design", "Domain-driven_design"),
    ("Software Engineering", "Design", "Software design patterns", "Software_design_pattern"),
    # Semiconductor
    ("Semiconductor", "VLSI", "Very-large-scale integration", "Very-large-scale_integration"),
    ("Semiconductor", "ASIC", "Application-specific integrated circuits", "Application-specific_integrated_circuit"),
    ("Semiconductor", "FPGA", "Field-programmable gate arrays", "Field-programmable_gate_array"),
    ("Semiconductor", "SoC", "System on a chip", "System_on_a_chip"),
    ("Semiconductor", "STA", "Static timing analysis", "Static_timing_analysis"),
    ("Semiconductor", "EDA", "Electronic design automation", "Electronic_design_automation"),
    ("Semiconductor", "RTL", "Verilog", "Verilog"),
    ("Semiconductor", "RTL", "SystemVerilog", "SystemVerilog"),
    ("Semiconductor", "Architecture", "RISC-V", "RISC-V"),
    ("Semiconductor", "Fabrication", "Semiconductor device fabrication", "Semiconductor_device_fabrication"),
    # Cybersecurity
    ("Cybersecurity", "AppSec", "Computer security", "Computer_security"),
    ("Cybersecurity", "Offensive", "Penetration testing", "Penetration_test"),
    ("Cybersecurity", "AppSec", "OWASP", "OWASP"),
    ("Cybersecurity", "Cryptography", "Cryptography", "Cryptography"),
    ("Cybersecurity", "Cloud security", "Zero trust security model", "Zero_trust_security_model"),
    ("Cybersecurity", "AppSec", "SQL injection", "SQL_injection"),
    # Data Engineering
    ("Data Engineering", "Pipelines", "Data pipelines", "Data_pipeline"),
    ("Data Engineering", "Streaming", "Apache Kafka", "Apache_Kafka"),
    ("Data Engineering", "Batch", "Apache Spark", "Apache_Spark"),
    ("Data Engineering", "Storage", "Data lakes", "Data_lake"),
    ("Data Engineering", "ETL", "Extract, transform, load", "Extract,_transform,_load"),
    ("Data Engineering", "Warehousing", "Data warehouses", "Data_warehouse"),
    # Embedded Systems
    ("Embedded Systems", "Firmware", "Embedded systems", "Embedded_system"),
    ("Embedded Systems", "RTOS", "Real-time operating systems", "Real-time_operating_system"),
    ("Embedded Systems", "IoT", "Internet of things", "Internet_of_things"),
    ("Embedded Systems", "Robotics", "Robotics", "Robotics"),
    # Cloud & DevOps
    ("Cloud & DevOps", "DevOps", "DevOps", "DevOps"),
    ("Cloud & DevOps", "CI/CD", "Continuous integration", "Continuous_integration"),
    ("Cloud & DevOps", "IaC", "Infrastructure as code", "Infrastructure_as_code"),
    ("Cloud & DevOps", "Serverless", "Serverless computing", "Serverless_computing"),
]

KINDS = [
    ("overview", "overview and fundamentals", "reference", "beginner", 0.88),
    ("projects", "open-source projects", "repository", "intermediate", 0.82),
    ("research", "research papers", "research", "advanced", 0.90),
    ("tutorials", "video tutorials and talks", "tutorial", "mixed", 0.80),
]


def slugify(value: str) -> str:
    value = value.lower()
    value = re.sub(r"[^a-z0-9]+", "-", value)
    return value.strip("-")


def build() -> list[dict]:
    rng = datetime(2026, 12, 1)
    items: list[dict] = []
    index = 0

    for domain, subdomain, topic, wiki in TOPICS:
        t_slug = slugify(topic)
        for kind, kind_title, source_type, difficulty, quality in KINDS:
            if kind == "overview":
                url = f"https://en.wikipedia.org/wiki/{wiki}"
            elif kind == "projects":
                url = f"https://github.com/topics/{t_slug}"
            elif kind == "research":
                url = f"https://arxiv.org/search/?query={quote(topic)}&searchtype=all"
            else:
                url = f"https://www.youtube.com/results?search_query={quote(topic + ' tutorial')}"

            published = rng - timedelta(days=(index * 13) % 1080)
            items.append(
                {
                    "id": f"{slugify(domain)}-{t_slug}-{kind}",
                    "title": f"{topic} — {kind_title}",
                    "description": (
                        f"{kind_title.capitalize()} covering {topic} in the "
                        f"{domain} domain ({subdomain})."
                    ),
                    "domain": domain,
                    "subdomain": subdomain,
                    "difficulty": difficulty,
                    "source_type": source_type,
                    "source_url": url,
                    "published_at": published.isoformat(),
                    "quality_score": quality,
                    "language": "en",
                }
            )
            index += 1

    return items


def main() -> None:
    items = build()
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(items, indent=2), encoding="utf-8")
    print(f"Wrote {len(items)} items to {OUT}")


if __name__ == "__main__":
    main()
