#!/usr/bin/env bash
set -euo pipefail
# Run from Del1 using Java 21.
root=../Del3
mkdir -p "$root/results"
cp "$root/test-engine/expected-results.csv" "$root/results/expected-baseline.csv"
cp "$root/results/blackbox-results.txt" "$root/results/blackbox-baseline.txt"
cp "$root/results/test-summary.csv" "$root/results/test-summary-baseline.csv"
mkdir -p "$root/blackbox-tests/loops"
cat > "$root/blackbox-tests/loops/EnhancedFor.java" <<'EOF'
public class EnhancedFor { void test(int[] a) { for (int x : a) {} } }
EOF
mkdir -p "$root/blackbox-tests/operators"
cat > "$root/blackbox-tests/operators/UnaryOperators.java" <<'EOF'
public class UnaryOperators { int x = -2 + 3; }
EOF
mkdir -p "$root/blackbox-tests/distinct-operators"
cat > "$root/blackbox-tests/distinct-operators/NoDistinctOperators.java" <<'EOF'
public class NoDistinctOperators {}
EOF
mkdir -p "$root/blackbox-tests/anti-hungarian"
cat > "$root/blackbox-tests/anti-hungarian/NestedField.java" <<'EOF'
public class NestedField { class Inner { int mValue; } }
EOF
python - <<'EOF'
import csv
from pathlib import Path
p=Path('../Del3/test-engine/expected-results.csv')
with p.open(newline='') as f: rows=list(csv.DictReader(f))
extra=[{'file': 'loops/EnhancedFor.java', 'check': 'LoopCount', 'expected': '1'}, {'file': 'operators/UnaryOperators.java', 'check': 'OperatorCount', 'expected': '3'}, {'file': 'distinct-operators/NoDistinctOperators.java', 'check': 'DistinctOperatorCount', 'expected': '0'}, {'file': 'anti-hungarian/NestedField.java', 'check': 'AntiHungarian', 'expected': '1'}]
seen={(r['file'],r['check']) for r in rows}
rows.extend(r for r in extra if (r['file'],r['check']) not in seen)
with p.open('w',newline='') as f:
 w=csv.DictWriter(f,fieldnames=['file','check','expected']); w.writeheader(); w.writerows(rows)
EOF
mvn compile exec:java 2>&1 | tee "$root/results/blackbox-results.txt"
python "$root/test-engine/verify_results.py"
