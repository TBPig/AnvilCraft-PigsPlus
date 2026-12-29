"""为同一个模组版本固定各分支提交，并校验、归档每套 NeoForge 产物。"""

import base64
import json
import os
import re
import shutil
import subprocess
import sys
import tomllib
from pathlib import Path
from zipfile import ZipFile


BRANCHES = {
    "1.21.1": "releases/1.21.1/1.6",
    "26.4.1": "port/26.4.1/1.6",
}


def minecraft_version():
    with Path("gradle/libs.versions.toml").open("rb") as catalog:
        return tomllib.load(catalog)["versions"]["minecraft"]


def github(path):
    endpoint = f"repos/{os.environ['GITHUB_REPOSITORY']}/{path}"
    return json.loads(subprocess.check_output(["gh", "api", endpoint]))


def plan(version):
    if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+(?:[-+][a-zA-Z][0-9A-Za-z.-]*)?", version):
        raise ValueError("Use a mod version such as 2.18.6 without a Minecraft prefix")
    anchor = minecraft_version()
    if anchor not in BRANCHES:
        raise ValueError(f"Unsupported release branch for Minecraft {anchor}")

    targets = []
    for mc, branch in BRANCHES.items():
        # 标签所在分支必须使用触发事件的提交，避免发版期间的后续提交混入产物。
        if mc == anchor:
            sha = os.environ["GITHUB_SHA"]
            properties = Path("gradle.properties").read_text(encoding="utf-8")
        else:
            sha = github(f"git/ref/heads/{branch}")["object"]["sha"]
            blob = github(f"contents/gradle.properties?ref={sha}")
            properties = base64.b64decode(blob["content"]).decode("utf-8")
        props = dict(line.split("=", 1) for line in properties.splitlines() if "=" in line)
        target = {key: props[key] for key in (
            "java_version", "mod_id", "mod_name", "upload", "modrinth_id", "curseforge_id"
        )}
        targets.append(dict(target, mc=mc, sha=sha))
        print(f"Minecraft {mc} · {branch} @ {sha}")

    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        print("targets=" + json.dumps(targets), file=output)


def stage(version, mc, mod_id):
    if minecraft_version() != mc:
        raise ValueError(f"Expected a Minecraft {mc} checkout")
    base = f"{mod_id}-neoforge"
    libs = Path("build/libs")
    main = libs / f"{base}-{version}.jar"
    sources = libs / f"{base}-{version}-sources.jar"
    with ZipFile(main) as jar:
        with jar.open("META-INF/neoforge.mods.toml") as metadata:
            mods = tomllib.load(metadata)["mods"]
    if not any(mod["modId"] == mod_id and mod["version"] == version for mod in mods):
        raise ValueError(f"Expected {mod_id} version {version} inside {main}")

    dist = Path("build/dist")
    dist.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(main, dist / f"{base}-{mc}-{version}.jar")
    shutil.copyfile(sources, dist / f"{base}-{mc}-{version}-sources.jar")


if __name__ == "__main__":
    if sys.argv[1] == "plan":
        plan(os.environ["RELEASE_VERSION"])
    elif sys.argv[1] == "stage":
        stage(os.environ["RELEASE_VERSION"], sys.argv[2], sys.argv[3])
    else:
        raise SystemExit("Expected plan or stage")
