"""Export the character motion data of the final site (js/art-char.js) to data/characters_motion.json.

    python -I tools/export_data.py <site dir> <package dir>

Reads the literal data blocks of art-char.js (no copy by hand, so the app data cannot drift from the site) and
writes one JSON for the Compose port: characters, states, motions, per-character clips and status, the state ->
motion map, the motion plans and tracks for what was not filmed, and the L3.6 pose-hit fallback.
"""
import json, os, re, sys

site, pkg = sys.argv[1], sys.argv[2]
js = open(os.path.join(site, 'js/art-char.js'), encoding='utf-8').read()


def block(marker, opener='{'):
    i = js.index(marker); i = js.index(opener, i)
    close = '}' if opener == '{' else ']'
    depth, q, k = 0, None, i
    while True:
        c = js[k]
        if q:
            if c == '\\': k += 1
            elif c == q: q = None
        elif c in '\'"`': q = c
        elif c in '{[': depth += 1
        elif c in '}]':
            depth -= 1
            if depth == 0: return js[i:k + 1]
        k += 1


def lit(src):
    """A JS object literal of plain data -> Python (keys quoted, JS keywords mapped, nothing else evaluated)."""
    out, q, k = [], None, 0
    while k < len(src):   # quote bare keys outside strings only
        c = src[k]
        if q:
            out.append(c)
            if c == '\\': out.append(src[k + 1]); k += 1
            elif c == q: q = None
        elif c in '\'"':
            q = c; out.append(c)
        else:
            m = re.match(r'([A-Za-z_$][\w$]*)(\s*:)', src[k:])
            prev = ''.join(out).rstrip()[-1:] if out else ''
            if m and prev in ('{', ','):
                out.append(f'"{m.group(1)}"{m.group(2)}'); k += m.end(); continue
            m2 = re.match(r'(true|false|null)\b', src[k:])
            if m2 and (not out or not (out[-1].isalnum() or out[-1] == '_')):
                out.append({'true': 'True', 'false': 'False', 'null': 'None'}[m2.group(1)]); k += m2.end(); continue
            out.append(c)
        k += 1
    return eval(''.join(out), {'__builtins__': {}}, {})


clips = lit(block('EMA.CLIPS = {'))
clips.update(lit(block('Object.assign(EMA.CLIPS, {')))
motions = lit(block('EMA.MOTIONS = [', '['))
clip_for = lit(block('EMA.CLIP_FOR = {'))
for k in ('g9f', 'bacm', 'bacf'):   # art-char.js: Object.assign({}, CLIP_FOR.g9m, { welcome: 'wave' })
    assert "['g9f', 'bacm', 'bacf'].forEach((k) => (EMA.CLIP_FOR[k] = Object.assign({}, EMA.CLIP_FOR.g9m, { welcome: 'wave' })))" in js
    clip_for[k] = dict(clip_for['g9m'], welcome='wave')
tracks = json.loads(block('EMA.TRACKS = {'))
plan = lit(block('EMA.PLAN = {'))
role = lit(block('const ROLE = {'))
full_h = lit(block('EMA.FULL_H = {'))
track_loop = lit(block('EMA.TRACK_LOOP = {'))
moods = lit(block('EMA.MOODS = [', '['))
lead = lit(block('const LEAD = {')); lead_skip = lit(block('const LEAD_SKIP = {'))
pfx = lit(block('const PFX = {')); prop = lit(block('const PROP = {'))
chars_src = block('EMA.CHARS = {')
chars = {}
for k in ('g9f', 'g9m', 'bacm', 'bacf'):
    line = re.search(r'\b%s: \{([^\n]*)\},?\n' % k, chars_src).group(1)
    g = lambda key: re.search(r"\b%s: '([^']*)'" % key, line).group(1)
    d = re.search(r"d: \{ ar: '([^']*)', en: '([^']*)' \}", line)
    chars[k] = {'stage': g('stage'), 'default': 'def: true' in line, 'name': {'ar': g('ar'), 'en': g('en')},
                'description': {'ar': d.group(1), 'en': d.group(2)}}


def status(k, mid):   # = EMA.motionStatus
    c = clips.get(k, {}).get(mid)
    if c: return 'partial' if c.get('partial') else 'full'
    P = plan.get(mid)
    if not P: return 'none'
    s = P['status']
    return s.get(k, s.get('all')) if isinstance(s, dict) else s


LABEL = {'full': {'ar': 'حركة فعلية مكتملة', 'en': 'Complete real motion'}, 'partial': {'ar': 'حركة فعلية جزئية', 'en': 'Partial real motion'},
         'track': {'ar': 'وضعية متحركة', 'en': 'Animated pose'}, 'tnear': {'ar': 'وضعية متحركة', 'en': 'Animated pose'},
         'sub': {'ar': 'بديل مناسب', 'en': 'Suitable substitute'}, 'none': {'ar': 'حركة غير متوفرة', 'en': 'Not available'}}
states = ['idle'] + [m['id'] for m in moods]
kinds = ['g9f', 'g9m', 'bacm', 'bacf']
out_clips = {}
for k in kinds:
    out_clips[k] = {}
    for mid, c in clips.get(k, {}).items():
        f = c.get('file', mid)
        e = {'file': f'clip_{k}_{f}.webp', 'ms': c['ms'], 'peakMs': c['peak'], 'end': c['end'],
             'tallTop': round(c.get('tall', 0), 5), 'partial': bool(c.get('partial')), 'effects': c.get('fx', True) is not False,
             'label': {'ar': c['ar'], 'en': c['en']}}
        if c.get('note'): e['note'] = c['note']
        out_clips[k][mid] = e
data = {
    'version': 'L3.13-RC3', 'source': 'UI_UX_DESIGNER/level_03_FINAL_RC3_2026-12-16_site/js/art-char.js',
    'fps': 24, 'clipFrame': {'width': 480, 'heightSquare': 480, 'tallTopIsFractionOfWidth': True},
    'rules': {'minAnimatedSizeDp': 72, 'busts': 'still', 'reducedMotion': 'still of the state, no motion',
              'oneClipPerFigure': True, 'idleReplayDelayMs': [4000, 8000], 'toIdle': 'direct cut once idle has its first frame (no crossfade)', 'oneBodyAtATime': True,
              'failTimeoutMs': 2500, 'preload': 'idle clip only; a gesture loads on first play and stays cached'},
    'characters': chars, 'states': states, 'stateLabels': {m['id']: {'ar': m['ar'], 'en': m['en']} for m in moods},
    'motions': motions, 'stateToMotion': clip_for, 'statusLabels': LABEL,
    'status': {k: {m['id']: status(k, m['id']) for m in motions} for k in kinds},
    'clips': out_clips,
    'stills': {k: {s: f'char_{k}_{s}.webp' for s in states} for k in kinds},
    'fullBody': {'heightPx': full_h, 'files': {k: sorted(f[:-5] for f in os.listdir(os.path.join(pkg, 'full')) if f.startswith(f'full_{k}_')) for k in full_h}},
    'plans': plan, 'planRoles': role, 'tracks': tracks, 'trackLoop': list(track_loop),
    'poseHitFallback': {'lead': lead, 'skip': lead_skip}, 'effects': {'stateEffect': pfx, 'stateProp': prop},
}
# consistency checks
for k in kinds:
    assert set(data['status'][k]) == {m['id'] for m in motions}
    for s in states: assert os.path.exists(os.path.join(pkg, 'stills', data['stills'][k][s])), (k, s)
    for mid, c in out_clips[k].items(): assert os.path.exists(os.path.join(pkg, 'clips_android', c['file'])), c['file']
json.dump(data, open(os.path.join(pkg, 'data/characters_motion.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
cnt = {k: {} for k in kinds}
for k in kinds:
    for s in data['status'][k].values(): cnt[k][s] = cnt[k].get(s, 0) + 1
print(json.dumps(cnt), len(json.dumps(data, ensure_ascii=False)) // 1024, 'KB')
