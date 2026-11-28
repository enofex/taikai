"""MkDocs hook that builds the rule index of the homepage from the rule reference.

The homepage lists every rule of every group with a link into the reference. The
list is read from the reference pages on every build, so it never falls behind:
a rule is a heading such as ### `noAutowiredFields` { #spring-noAutowiredFields },
or, in a section without such headings, a row such as | `namesShouldEndWithService()` |
of its table.

MkDocs loads a hook once per process, so restart `mkdocs serve` after changing this
file. Changes to the reference pages are picked up on every build.
"""

import re
from pathlib import Path

from mkdocs.exceptions import PluginError

# key, title, configurer, page, sections to read (None for all), description
GROUPS = [
    ("java", "Java", "java(…)", "reference/java.md",
     ["Classes", "Fields", "Methods", "Usage Restrictions"],
     "Classes, fields, methods and the types they use."),
    ("naming", "Imports and naming", "imports(…), naming(…)", "reference/java.md",
     ["Imports", "Naming"],
     "Dependency cycles, forbidden imports and naming conventions."),
    ("spring", "Spring", "spring(…)", "reference/spring.md", None,
     "Injection, proxies, controllers, services, repositories and transactions."),
    ("test", "Test", "test(…)", "reference/test.md", None,
     "JUnit tests that run and actually assert something."),
    ("quarkus", "Quarkus", "quarkus(…)", "reference/quarkus.md", None,
     "Injection, resources, Panache and AI services."),
    ("jpa", "JPA", "jpa(…)", "reference/jpa.md", None,
     "Entity visibility, identifiers, versions and names."),
    ("logging", "Logging", "logging(…)", "reference/logging.md", None,
     "Logger fields with a fixed name and modifiers."),
    ("metrics", "Metrics", "metrics(…)", "reference/metrics.md", None,
     "Limits for inheritance, size, coupling and visibility."),
    ("kotlin", "Kotlin", "kotlin { }", "kotlin.md", ["Kotlin-Specific Rules"],
     "Source-aware rules for Kotlin declarations."),
]

HEADING_RULE = re.compile(r"^### `(\w+)` \{ ?#([\w-]+) ?\}", re.M)
TABLE_RULE = re.compile(r"^\| `(\w+)\(", re.M)
CAMEL_HUMP = re.compile(r"(?<=[a-z])(?=[A-Z])")


def on_config(config):
    docs = Path(config["docs_dir"])
    groups = [_group(docs, *group) for group in GROUPS]
    config["extra"]["rule_index"] = {
        "groups": groups,
        "total": sum(group["count"] for group in groups),
    }
    return config


def _group(docs, key, title, configurer, page, wanted, description):
    url = _url(page)
    sections = []
    for name, body in _sections((docs / page).read_text(encoding="utf-8")):
        if wanted is not None and name not in wanted:
            continue
        rules = _rules(body, url, _slug(name))
        if rules:
            sections.append({"title": name, "rules": rules})

    count = sum(len(section["rules"]) for section in sections)
    if count == 0:
        raise PluginError(f"rule_index: no rules found for '{title}' in {page}")

    return {
        "key": key,
        "title": title,
        "configurer": configurer,
        "description": description,
        "url": url,
        "sections": sections,
        "count": count,
    }


def _sections(text):
    """Splits a page into its level-2 sections, ignoring headings in code blocks."""
    sections, name, lines, fenced = [], None, [], False
    for line in text.split("\n"):
        if line.startswith("```"):
            fenced = not fenced
        if not fenced and line.startswith("## "):
            if name is not None:
                sections.append((name, "\n".join(lines)))
            name, lines = line[3:].strip(), []
        elif name is not None:
            lines.append(line)
    if name is not None:
        sections.append((name, "\n".join(lines)))
    return sections


def _rules(body, url, section_anchor):
    rules, seen = [], set()
    for name, anchor in HEADING_RULE.findall(body):
        if name not in seen:
            seen.add(name)
            rules.append(_rule(name, f"{url}#{anchor}"))
    if rules:
        # Tables in a section with rule headings list something else, such as
        # the predefined import patterns.
        return rules
    # Rules in tables have no heading of their own, so they link to their section.
    for name in TABLE_RULE.findall(body):
        if name not in seen:
            seen.add(name)
            rules.append(_rule(name, f"{url}#{section_anchor}"))
    return rules


def _rule(name, url):
    # Long names may only wrap between the words of their camel case
    return {"name": name, "display": CAMEL_HUMP.sub("<wbr>", name), "url": url}


def _url(page):
    path = page[:-len(".md")]
    return f"{path[:-len('index')]}" if path.endswith("index") else f"{path}/"


def _slug(title):
    """The anchor that Python-Markdown generates for a heading."""
    slug = re.sub(r"[^\w\s-]", "", title).strip().lower()
    return re.sub(r"[-\s]+", "-", slug)
