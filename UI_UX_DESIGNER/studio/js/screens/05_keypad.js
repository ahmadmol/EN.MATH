/* L1-27 (revised): ONE math keypad for the whole app — lesson player, exam and solver.
   Same 5-column grid and the same side column everywhere (delete, ←, →, the action key).
   A context only chooses which tabs show and what the action key says:
     player  K.mathKb('num', { tabs: ['num'], enter: 'Check' })
     exam    K.mathKb('num', { tabs: ['num', 'fn', 'calc'], enter: 'New line' })
     solver  K.mathKb(tab)   (all four tabs, 'Solve')
   Compose: one MathKeypad(tabs, action) composable; the layout tables below are its data. Styles: .tl-k* in 70_tools.js. */
(function () {
  const { t, M, ico } = K;
  const I = (s) => `<i>${s}</i>`;
  const x = I('x');
  const F = M.frac;
  const box = '<span class="tl-bx"></span>';
  const kFrac = `<span class="tl-kfrac">${box}<b></b>${box}</span>`;
  const kSqrt = `<span class="tl-ksq">√${box}</span>`;
  const sl = '<span class="tl-bx"></span>';
  const KB = {
    num: [
      [x, '(', ')', '=', kFrac], ['7', '8', '9', ['÷', 'op'], kSqrt], ['4', '5', '6', ['×', 'op'], `${sl}<sup>2</sup>`],
      ['1', '2', '3', ['−', 'op'], `${sl}<sup>${sl}</sup>`], ['0', '.', 'π', ['+', 'op'], ','],
    ],
    fn: [
      ['sin', 'cos', 'tan', 'π', '°'], ['ln', `${I('e')}<sup>${x}</sup>`, I('e'), 'log', `|${sl}|`],
      [kSqrt, `<sup style="vertical-align:6px">${I('n')}</sup>${kSqrt}`, `${sl}<sup>2</sup>`, `${sl}<sup>${sl}</sup>`, `${sl}<sup>−1</sup>`],
      [x, '(', ')', '=', kFrac], [['+', 'op'], ['−', 'op'], ['×', 'op'], ['÷', 'op'], ','],
    ],
    rel: [
      [x, I('y'), I('a'), I('b'), I('m')], ['=', '≠', '<', '>', '≤'], ['≥', '∈', 'ℝ', '∅', '∪'],
      [`<span class="sm">]${sl},${sl}[</span>`, `<span class="sm">[${sl},${sl}]</span>`, `<span class="sm">{${sl}}</span>`, '∞', '±'],
      [['+', 'op'], ['−', 'op'], ['×', 'op'], ['÷', 'op'], ','],
    ],
    calc: [
      ['<span class="sm">lim</span>', '→', '+∞', '−∞', `${sl}<sup>+</sup>`],
      [`${I('f')} ′`, `<span class="sm">${F(I('d'), `${I('d')}${x}`).replace('class="frac"', 'class="tl-kfrac" style="font-size:14px"')}</span>`, `<span class="sm"><span style="font-size:24px">∫</span>${sl}${I('d')}${x}</span>`, `<span style="display:inline-flex;align-items:center;gap:1px"><span style="font-size:26px">∫</span><span style="display:inline-flex;flex-direction:column;font-size:12px;line-height:1.25">${I('b')}${I('a')}</span>${sl}</span>`, `${I('u')}<sub>${I('n')}</sub>`],
      [`${I('u')}<sub style="font-size:12px">${I('n')}+1</sub>`, 'ln', `${I('e')}<sup>${x}</sup>`, `|${sl}|`, kSqrt],
      [x, '(', ')', '=', kFrac], [['+', 'op'], ['−', 'op'], ['×', 'op'], ['÷', 'op'], ','],
    ],
  };
  const TABS = [['num', '123', 'أعداد', 'Numbers'], ['fn', `${I('f')}(${x})`, 'توابع', 'Functions'], ['rel', `${x} ≤`, 'علاقات', 'Relations'], ['calc', 'lim', 'تحليل', 'Calculus']];
  const mathKb = (tab = 'num', { enter = t('حلّ', 'Solve'), enterDim = false, press = '', tabs = ['num', 'fn', 'rel', 'calc'], above = '' } = {}) => {
    const rows = KB[tab];
    const util = [`<span class="tl-k ut" aria-label="${t('حذف', 'Delete')}">${ico('backspace', 22)}</span>`, `<span class="tl-k ut" aria-label="${t('حرّك المؤشر يسارًا', 'Cursor left')}"><span style="display:inline-flex;align-items:center;gap:1px">${ico('chevL', 20)}<i style="width:2px;height:20px;background:currentColor;border-radius:1px"></i></span></span>`, `<span class="tl-k ut" aria-label="${t('حرّك المؤشر يمينًا', 'Cursor right')}"><span style="display:inline-flex;align-items:center;gap:1px"><i style="width:2px;height:20px;background:currentColor;border-radius:1px"></i>${ico('chevR', 20)}</span></span>`,
      `<span class="tl-k eq txt h2 ${enterDim ? 'dim' : ''}">${ico('check', 22)}<span>${enter}</span></span>`];
    /* tinted = structure/function keys (this tab's own rows, the template column of 123); plain = digits and shared rows */
    const isFn = (i, j) => (tab === 'num' ? j === 4 && i < 4 : i < 3);
    const cell = (c, i, j) => { const [l, cls] = Array.isArray(c) ? c : [c, isFn(i, j) ? 'fn' : '']; return `<span class="tl-k ${cls} ${press && press === l ? 'press' : ''}"><span>${l}</span></span>`; };
    let grid = '';
    rows.forEach((r, i) => { grid += r.map((c, j) => cell(c, i, j)).join('') + (i < 4 ? util[i] : ''); });
    const shown = TABS.filter(([k]) => tabs.includes(k));
    return `${above}<div class="tl-kp">
      ${shown.length > 1 ? `<div class="tl-kbtabs" style="direction:${K.AR ? 'rtl' : 'ltr'}">${shown.map(([k, g, a, e]) => `<span class="${k === tab ? 'on' : ''}"><span class="gl" dir="ltr" style="unicode-bidi:isolate">${g}</span>${shown.length > 3 ? '' : `<span class="fs-hide">${t(a, e)}</span>`}</span>`).join('')}</div>` : ''}
      <div class="tl-kgrid" style="grid-template-columns:repeat(5,1fr) 1.12fr">${grid}</div></div>`;
  };
  K.mathKb = mathKb;
})();
