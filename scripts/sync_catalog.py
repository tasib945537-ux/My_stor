#!/usr/bin/env python3
"""Build My Stor catalogue from official F-Droid metadata and curated GitHub releases."""
import json
import os
import urllib.request

OUT = "catalog/apps.json"
FDROID_INDEX = "https://f-droid.org/repo/index-v1.json"
GITHUB_REPOS = [
    "termux/termux-app",
    "TeamNewPipe/NewPipe",
    "NeoApplications/Neo-Store",
    "FossifyOrg/Gallery",
    "FossifyOrg/File-Manager",
    "Kunzisoft/KeePassDX",
    "MuntashirAkon/AppManager",
]
HEADERS = {"User-Agent": "MyStor-Catalogue/1.0", "Accept": "application/vnd.github+json"}
BLOCKED_TERMS = (
    "casino", "gambling", "sports betting", "betting", "sportsbook", "poker",
    "slot machine", "lottery", "adult", "porn", "xxx", "dating", "hookup",
    "vape", "cigarette", "tobacco", "alcohol", "beer", "wine", "whisky",
    "marijuana", "cannabis", "weed", "cbd", "steroid", "recreational drug",
    "firearm", "weapon", "gun", "rifle", "pistol", "ammunition", "ammo",
    "knife", "taser", "pepper spray", "explosive", "detonator", "grenade",
    "bomb", "prediction market", "stunt challenge"
)

def age_appropriate(app):
    text = " ".join(str(app.get(k, "")) for k in ("name", "summary", "description", "categories")).casefold()
    return not any(term in text for term in BLOCKED_TERMS)

def get_json(url, github=False):
    req = urllib.request.Request(url, headers=HEADERS if github else {"User-Agent": "MyStor-Catalogue/1.0"})
    with urllib.request.urlopen(req, timeout=45) as response:
        return json.loads(response.read().decode("utf-8"))

def main():
    rows = {}
    index = get_json(FDROID_INDEX)
    apps = index.get("apps", [])
    packages = index.get("packages", {})
    if isinstance(apps, dict):
        app_items = list(apps.items())
    else:
        app_items = [(str(app.get("packageName") or app.get("package_name") or ""), app) for app in apps]
    for app_id, app in app_items:
        if not app_id or not age_appropriate(app):
            continue
        versions = packages.get(app_id, []) if isinstance(packages, dict) else []
        if not versions:
            continue
        version = versions[0]
        apk_name = version.get("apkName")
        digest = version.get("hash")
        if not apk_name or not digest or not str(apk_name).lower().endswith(".apk"):
            continue
        name = app.get("name") or app_id
        category = (app.get("categories") or ["Utilities"])[0]
        rows[app_id] = {
            "name": str(name), "category": str(category),
            "detail": str(app.get("summary") or "Free and open-source app"),
            "url": str(app.get("webSite") or f"https://f-droid.org/packages/{app_id}/"),
            "access": "Free", "downloadUrl": f"https://f-droid.org/repo/{apk_name}",
            "sha256": str(digest).lower(), "version": str(version.get("versionName") or ""),
            "packageId": app_id, "source": "F-Droid"
        }

    # GitHub assets are listed only when the release API supplies a SHA-256 digest.
    for repo in GITHUB_REPOS:
        if " " in repo or "आ" in repo:
            continue
        try:
            release = get_json(f"https://api.github.com/repos/{repo}/releases/latest", github=True)
            for asset in release.get("assets", []):
                name = asset.get("name", "")
                digest = asset.get("digest") or ""
                release_text = (repo + " " + name + " " + str(release.get("name", "")) + " " + str(release.get("body", ""))).casefold()
                if any(term in release_text for term in BLOCKED_TERMS):
                    continue
                if not name.lower().endswith(".apk") or not digest.startswith("sha256:"):
                    continue
                key = f"github:{repo}:{name}"
                rows[key] = {
                    "name": f"{repo.split('/')[-1]} ({release.get('tag_name', 'latest')})",
                    "category": "Developer Releases",
                    "detail": f"Developer-published APK • {name}",
                    "url": release.get("html_url") or f"https://github.com/{repo}/releases",
                    "access": "Free", "downloadUrl": asset.get("browser_download_url"),
                    "sha256": digest.split(":", 1)[1].lower(),
                    "version": str(release.get("tag_name") or ""),
                    "packageId": "", "source": f"GitHub: {repo}"
                }
        except Exception as exc:
            print(f"Skipping {repo}: {exc}")

    # Preserve hand-maintained official store entries (including paid Minecraft store listing).
    try:
        with open(OUT, encoding="utf-8") as f:
            existing = json.load(f)
        for item in existing:
            if not item.get("downloadUrl"):
                rows["manual:" + str(item.get("name", "app"))] = item
    except (OSError, ValueError):
        pass

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        json.dump(sorted(rows.values(), key=lambda x: x["name"].casefold()), f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(f"Wrote {len(rows)} listings to {OUT}")

if __name__ == "__main__":
    main()
