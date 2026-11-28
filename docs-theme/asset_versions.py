"""MkDocs hook that adds a content hash to the URLs of the site's own stylesheets
and scripts, such as css/extra.css?v=1a2b3c4d.

GitHub Pages lets browsers cache files for ten minutes. The assets of Material for
MkDocs carry a hash in their file names, but ours do not, so after a deploy a
browser could combine the new pages with an old stylesheet and show a broken
layout. The hash changes with the content of a file, so browsers load a changed
file at once and keep using an unchanged one.

MkDocs loads a hook once per process, so restart `mkdocs serve` after changing this
file.
"""

import hashlib
from pathlib import Path

ASSET_DIRS = ("css", "javascripts")


def on_config(config):
    docs = Path(config["docs_dir"])
    versions = {
        path.relative_to(docs).as_posix(): _hash(path)
        for folder in ASSET_DIRS
        for path in sorted((docs / folder).rglob("*"))
        if path.is_file()
    }

    config["extra_css"] = [_versioned(path, versions) for path in config["extra_css"]]
    for index, script in enumerate(config["extra_javascript"]):
        if isinstance(script, str):
            config["extra_javascript"][index] = _versioned(script, versions)
        else:
            script.path = _versioned(script.path, versions)

    # For assets that templates reference themselves, such as javascripts/home.js
    config["extra"]["asset_versions"] = versions
    return config


def _versioned(path, versions):
    version = versions.get(path)
    return f"{path}?v={version}" if version else path


def _hash(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()[:10]
