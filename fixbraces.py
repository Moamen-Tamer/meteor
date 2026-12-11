import sys

path = sys.argv[1]
src = open(path, 'rb').read().decode('utf-8', 'replace')
lines = src.split('\n')
BS = chr(92)
depth = 0
in_block_comment = False
for i, line in enumerate(lines, 1):
    j = 0
    in_str = None
    start_depth = depth
    while j < len(line):
        ch = line[j]
        if in_block_comment:
            if ch == '*' and j + 1 < len(line) and line[j + 1] == '/':
                in_block_comment = False
                j += 2
                continue
            j += 1
            continue
        if in_str is not None:
            if ch == BS:
                j += 2
                continue
            if ch == '$' and j + 1 < len(line) and line[j + 1] == '{':
                j += 2
                tmpl_depth = 1
                while j < len(line) and tmpl_depth > 0:
                    c2 = line[j]
                    if c2 == '{':
                        tmpl_depth += 1
                    elif c2 == '}':
                        tmpl_depth -= 1
                    j += 1
                continue
            if ch == in_str:
                in_str = None
            j += 1
            continue
        if ch == '/' and j + 1 < len(line) and line[j + 1] == '/':
            break
        if ch == '/' and j + 1 < len(line) and line[j + 1] == '*':
            in_block_comment = True
            break
        if ch == '"' or ch == "'":
            in_str = ch
        elif ch == '{':
            depth += 1
        elif ch == '}':
            depth -= 1
        j += 1
    if start_depth >= 0 and depth < 0:
        print(f"NEGATIVE at line {i}: {line.strip()[:70]}")
    if i == len(lines):
        print(f"FINAL_DEPTH={depth}")
