import { cp, mkdir, rm } from 'node:fs/promises';
await rm('android/app/src/main/assets/www',{recursive:true,force:true});
await mkdir('android/app/src/main/assets/www',{recursive:true});
await cp('web','android/app/src/main/assets/www',{recursive:true});
console.log('Web 资源已同步到 Android assets');
