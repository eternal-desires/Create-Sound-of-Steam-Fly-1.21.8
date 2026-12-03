# Restores the client assets (textures, models, sounds, lang, ponder scenes) that this repository does not contain.
# Sound of Steam's assets are All Rights Reserved by the Sound of Steam Development Team, so they are taken from your
# own copy of the original mod jar instead of being redistributed here.
#
#   python tools/fetch_assets.py path/to/pipeorgans-0.9.2.1+1.21.1.jar
#
# It extracts assets/pipeorgans/** into src/main/resources/assets and adds the item model definitions that 1.21.4+
# needs (assets/pipeorgans/items/*.json, generated from the item models). Rerunnable.
import json, os, sys, zipfile

PROJECT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DST = os.path.join(PROJECT, 'src', 'main', 'resources')

if len(sys.argv) != 2:
    sys.exit(__doc__ or 'usage: fetch_assets.py <original pipeorgans jar>')

n = 0
with zipfile.ZipFile(sys.argv[1]) as jar:
    for name in jar.namelist():
        if name.startswith('assets/pipeorgans/') and not name.endswith('/'):
            out = os.path.join(DST, *name.split('/'))
            os.makedirs(os.path.dirname(out), exist_ok=True)
            with jar.open(name) as src, open(out, 'wb') as dst:
                dst.write(src.read())
            n += 1
if n == 0:
    sys.exit('No assets/pipeorgans/ in ' + sys.argv[1] + ' - is it the Sound of Steam jar?')

models = os.path.join(DST, 'assets', 'pipeorgans', 'models', 'item')
items = os.path.join(DST, 'assets', 'pipeorgans', 'items')
os.makedirs(items, exist_ok=True)
for f in os.listdir(models):
    name = f[:-len('.json')]
    if name == 'worm':
        continue  # target of the tuning wire's "variant" override, which the mod never registers
    with open(os.path.join(items, f), 'w', encoding='utf-8', newline='\n') as out:
        json.dump({'model': {'type': 'minecraft:model', 'model': 'pipeorgans:item/' + name}}, out, indent=2)
print('Extracted', n, 'asset files and', len(os.listdir(items)), 'item model definitions')
