// Configurația Tailwind a aplicației (înainte stătea în index.html și se compila în telefon, la fiecare pornire).
const path = require('path');
const R = path.join(__dirname, '..', '..') + '/';
module.exports = {
  darkMode: 'class',
  content: [R + 'index.html', R + 'familie.js', R + 'apk.js', R + 'rugaciuni.js', R + 'autoscroll.js'],
  // clase construite din bucăți în cod (grid-cols-${n}); cele scrise întreg se găsesc singure
  safelist: [{ pattern: /^grid-cols-([1-9]|1[0-2])$/ }],
  theme: { extend: { opacity: { 98: '.98' }, scale: { 98: '.98' }, colors: { darkbg: '#0b1020', cardbg: '#151c2e', bordercol: '#243049' } } }
};
