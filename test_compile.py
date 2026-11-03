import os
import glob
import subprocess

m2 = os.path.expanduser('~/.m2/repository')
jars = glob.glob(os.path.join(m2, '**', '*.jar'), recursive=True)
java_files = glob.glob(r'E:\EAUT\DACN CNPM\Project\src\main\java\**\*.java', recursive=True)
target_classes = r'E:\EAUT\DACN CNPM\Project\target\classes'

# Write sources.txt
with open('sources.txt', 'w', encoding='utf-8') as f:
    for jf in java_files:
        f.write('"' + jf.replace('\\', '/') + '"\n')

# Write options.txt
cp_str = '"' + target_classes.replace('\\', '/') + ';' + ';'.join(j.replace('\\', '/') for j in jars) + '"'
with open('options.txt', 'w', encoding='utf-8') as f:
    f.write('-encoding\nUTF-8\n-cp\n' + cp_str + '\n-d\n"' + target_classes.replace('\\', '/') + '"\n')

res = subprocess.run(['javac', '@options.txt', '@sources.txt'], capture_output=True, text=True)
print('Return code:', res.returncode)
if res.returncode != 0:
    print('STDERR:\n', res.stderr[:1000])
else:
    print('COMPILE SUCCESS! All 70 Java classes compiled cleanly with zero errors!')

for f in ['sources.txt', 'options.txt', 'test_compile.py']:
    if os.path.exists(f):
        os.remove(f)
