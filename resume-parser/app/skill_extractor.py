import re

# IMPORTANT: starting with a dictionary-based skill extraction since it's beginner-friendly.
# I can use NLP techniques to identify skills that aren't in dictionary
# Skills  will be comp sci related for now, will expand upon later if needed

# Adding aliases to skills with multiple ways to name
SKILL_ALIASES = {
    "Java": ["Java"],
    "Python": ["Python"],
    "JavaScript": ["JavaScript", "JS"],
    "C++": ["C++"],
    "PHP": ["PHP"],
    "SQL": ["SQL"],
    "Spring Boot": ["Spring Boot", "SpringBoot"],
    "React": ["React", "React.js"],
    "Flask": ["Flask"],
    "Node.js": ["Node.js", "NodeJS"],
    "FastAPI": ["FastAPI"],
    "PostgreSQL": ["PostgreSQL", "Postgres"],
    "MySQL": ["MySQL"],
    "MongoDB": ["MongoDB"],
    "AWS": ["AWS", "Amazon Web Services"],
    "Microsoft Azure": ["Microsoft Azure", "Azure"],
    "Docker": ["Docker"],
    "Terraform": ["Terraform"],
    "C#": ["C#"],
    "Go": ["Go"],
    "Ruby": ["Ruby"],
    "TypeScript": ["TypeScript", "ts"],
    "Angular": ["Angular"],
    "Vue.js": ["Vue", "Vue.js"],
    "Django": ["Django"],
    "Express.js": ["Express", "Express.js"],
    "GCP": ["GCP", "Google Cloud Platform"],
    "JUnit": ["JUnit"],
    "Git": ["Git"],
    "GitHub": ["GitHub"],
    "Selenium": ["Selenium"],
    "Kubernetes": ["Kubernetes"],
}

def extract_skills(text: str) -> list[str]:

    matches = []

    if not text:
        return matches

    for skill, aliases in SKILL_ALIASES.items():

        for alias in aliases:

            # re.escape(skill) protects special characters in skill names
            pattern = r"(?<!\w)" + re.escape(alias) + r"(?!\w)"

            if re.search(pattern, text, re.IGNORECASE):
                matches.append(skill)
                break

    return matches
