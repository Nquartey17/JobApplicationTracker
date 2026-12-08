import re

EXPERIENCE_HEADINGS = [
    "experience",
    "work experience",
    "professional experience",
    "employment history",
    "work history",
    "career history",
    "professional background"
]

NEXT_SECTION_HEADINGS = [
    "education",
    "academic background",
    "academic history",
    "skills",
    "technical skills",
    "projects",
    "certifications",
    "awards",
    "publications",
    "volunteer experience",
    "references"
]

def extract_work_experience(text: str) -> dict:

    #Default results
    result = {
        "experience_section": "",
        "jobs": []
    }

    # Normalize whitespace within the text
    normalized_text = re.sub(r'\s+', ' ', text)

    # Find the beginning of the experience section
    start_pattern = (
        r'\b(?:work\s+experience|professional\s+experience|'
        r'employment\s+history|work\s+history|experience)\b'
    )

    start_match = re.search(start_pattern, normalized_text, re.IGNORECASE)

    if not start_match:
        return result

    # Find the beginning of the next section
    end_pattern = (
        r'\b(?:education|academic background|skills|technical skills|'
        r'projects|certifications|awards|publications|volunteer experience)\b'
    )

    remaining_text = normalized_text[start_match.end():]

    end_match = re.search(end_pattern, remaining_text, re.IGNORECASE)

    if end_match:
        experience_text = remaining_text[:end_match.start()]
    else:
        experience_text = remaining_text

    experience_text = experience_text.strip()

    # Identify job entries using date ranges
    date_pattern = (
        r'(?i)\b(?:Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|'
        r'May|Jun(?:e)?|Jul(?:y)?|Aug(?:ust)?|Sep(?:tember)?|'
        r'Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)\s+\d{4}'
        r'\s*[–—-]\s*'
        r'(?:Present|Current|'
        r'(?:Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|'
        r'May|Jun(?:e)?|Jul(?:y)?|Aug(?:ust)?|Sep(?:tember)?|'
        r'Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)\s+\d{4})'
    )

    date_matches = list(re.finditer(date_pattern, experience_text))

    jobs = []

    for index, match in enumerate(date_matches):

        # Get the text before and after the current date range
        entry_start = 0 if index == 0 else date_matches[index - 1].end()
        entry_end = date_matches[index + 1].start() if index + 1 < len(date_matches) else len(experience_text)

        entry_text = experience_text[entry_start:entry_end].strip()

        # Separate the job heading from the remaining entry text
        date_position = entry_text.find(match.group())

        job_heading = entry_text[:date_position].strip()

        # Remove bullet characters and extra whitespace
        job_heading = job_heading.strip("●•*- ")

        # Find the first line-like heading containing job information
        heading_match = re.search(
            r'([^|]+)\s*\|\s*([^|]+)\s*\|\s*([^|]+)\s*\|\s*(Full Time|Part Time|Contract|Internship)',
            entry_text,
            re.IGNORECASE
        )

        if heading_match:
            job_title = heading_match.group(1).strip()
            company = heading_match.group(2).strip()
            location = heading_match.group(3).strip()
            employment_type = heading_match.group(4).strip()
        else:
            job_title = None
            company = None
            location = None
            employment_type = None

        # Split the entry text into bullet items
        responsibilities = re.split(r"[●•▪◦]\s*", entry_text)

        # Remove empty items and surrounding whitespace
        responsibilities = [
            item.strip()
            for item in responsibilities
            if item.strip()
        ]

        # Remove the job heading and date range from the first item,
        # if they appear there
        if responsibilities:
            first_item = responsibilities[0]

            if job_title and first_item.startswith(job_title):
                first_item = first_item[len(job_title):].strip()

            if match.group().strip() in first_item:
                first_item = first_item.replace(match.group().strip(), "").strip()

            responsibilities[0] = first_item

        # Remove any empty item left after cleanup
        responsibilities = [
            item for item in responsibilities if item
        ]

        jobs.append({
            "job_title": job_title,
            "company": company,
            "location": location,
            "employment_type": employment_type,
            "date_range": match.group().strip(),
            "entry_text": entry_text,
            "responsibilities": responsibilities
        })

    result["experience_section"] = experience_text
    result["jobs"] = jobs

    return result