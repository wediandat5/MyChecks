import csv
import re
from pathlib import Path
from decimal import Decimal

root = Path(__file__).resolve().parents[1]
log = (root / "results/blackbox-results.txt").read_text(encoding="utf-8-sig")
actual = {}
audited = set()
current = None
for line in log.splitlines():
    if line.startswith("Testing: "):
        current = line.split("blackbox-tests", 1)[-1].replace("\\", "/").lstrip("/")
    elif line.strip() == "Audit done." and current:
        audited.add(current)
        current = None
    elif current:
        m = re.search(r": ([\w ]+): (\d+(?:\.\d+)?) TH \[(\w+)\]$", line)
        if m:
            actual.setdefault((current, m[3]), []).append(m[2])
        elif line.startswith("[WARN]") and line.endswith("[AntiHungarian]"):
            actual.setdefault((current, "AntiHungarian"), []).append(1)

with (root / "test-engine/expected-results.csv").open(newline="") as f:
    cases = list(csv.DictReader(f))
passed = 0
with (root / "results/test-summary.csv").open("w", newline="") as f:
    w = csv.writer(f)
    w.writerow(["file", "check", "expected", "actual", "status"])
    for case in cases:
        file, check, expected = (case[k] for k in ("file", "check", "expected"))
        values = actual.get((file, check), [])
        value = (str(len(values)) if check == "AntiHungarian" else
                 values[0] if len(values) == 1 else "MISSING_OR_DUPLICATE")
        ok = file in audited and value != "MISSING_OR_DUPLICATE" and Decimal(value) == Decimal(expected)
        passed += ok
        w.writerow([file, check, expected, value, "PASS" if ok else "FAIL"])
        print(f"{'PASS' if ok else 'FAIL'} {file}: expected={expected}, actual={value}")
print(f"Total: {len(cases)}, Passed: {passed}, Failed: {len(cases)-passed}")
raise SystemExit(0 if passed == len(cases) and cases and "[INFO] BUILD SUCCESS" in log else 1)
