# Converts the original 1.21.1 recipes (NeoForge Create 6.0.10 format) to Minecraft 1.21.8 / Create Fly 1.21.8.
# Reads orig-jar/data, writes pipeorgans-1.21.8/src/main/resources/data. Rerunnable.
import json, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))  # the workspace holding orig-jar/ (the original jar, extracted) and pipeorgans-1.21.8/
SRC = os.path.join(ROOT, 'orig-jar', 'data', 'pipeorgans', 'recipe')
DST = os.path.join(ROOT, 'pipeorgans-1.21.8', 'src', 'main', 'resources', 'data', 'pipeorgans', 'recipe')

def ing(i):
    if isinstance(i, list):
        out = [ing(x) for x in i]
        return out[0] if len(out) == 1 else out
    if isinstance(i, str):
        return i
    if 'item' in i and len(i) == 1:
        return i['item']
    if 'tag' in i and len(i) == 1:
        return '#' + i['tag']
    raise ValueError('unsupported ingredient %r' % (i,))

def single(r):
    ins = r['ingredients']
    assert len(ins) == 1, r
    return ing(ins[0])

def processing(r, top=True):
    t = r['type']
    out = {'type': t}
    if t == 'create:deploying':
        a, b = r['ingredients']
        out['target'] = ing(a)
        out['ingredient'] = ing(b)
        if r.get('keepHeldItem'):
            out['keep_held_item'] = True
    elif t in ('create:mixing', 'create:compacting'):
        out['ingredients'] = [ing(x) for x in r['ingredients']]
        if 'heatRequirement' in r:
            out['heat_requirement'] = r['heatRequirement']
    else:
        out['ingredient'] = single(r)
    if 'processingTime' in r:
        out['processing_time'] = r['processingTime']
    out['results'] = r['results']
    return out

def convert(r):
    t = r['type']
    if t == 'minecraft:crafting_shaped':
        r = dict(r)
        r['key'] = {k: ing(v) for k, v in r['key'].items()}
        return r
    if t == 'minecraft:stonecutting':
        r = dict(r)
        r['ingredient'] = ing(r['ingredient'])
        return r
    if t == 'create:sequenced_assembly':
        trans = r['transitional_item']['id']
        seq = []
        for step in r['sequence']:
            s = processing(step, False)
            # the transitional item flows through: Create Fly fills these placeholders
            if s['type'] == 'create:deploying':
                assert s['target'] == trans, step
                s['target'] = '$ingredient'
            else:
                assert s.get('ingredient') == trans, step
                s['ingredient'] = '$ingredient'
            s['results'] = ['$result']
            seq.append(s)
        assert len(r['results']) == 1
        out = {'type': t, 'ingredient': ing(r['ingredient']), 'transitional_item': r['transitional_item'],
               'result': r['results'][0], 'loops': r.get('loops', 1), 'sequence': seq}
        return out
    if t.startswith('create:'):
        return processing(r)
    raise ValueError(t)

n = 0
for dp, dn, fn in os.walk(SRC):
    for f in fn:
        src = os.path.join(dp, f)
        rel = os.path.relpath(src, SRC)
        out = convert(json.load(open(src, encoding='utf-8')))
        dst = os.path.join(DST, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(dst, 'w', encoding='utf-8', newline='\n') as fh:
            json.dump(out, fh, indent=2)
            fh.write('\n')
        n += 1
print(n, 'recipes converted')
