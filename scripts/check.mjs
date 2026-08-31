import { access, readFile } from 'node:fs/promises';
const files=['web/index.html','web/app.js','web/style.css','android/app/src/main/AndroidManifest.xml'];
for(const f of files) await access(f);
const html=await readFile('web/index.html','utf8');
if(!html.includes('大学英语周计划')) throw new Error('缺少应用标题');
console.log('Node 静态检查通过');
