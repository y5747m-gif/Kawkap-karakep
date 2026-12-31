/* يضبط الوضع الداكن قبل أول رسم للصفحة حتى لا يومض الثيم الفاتح
   عند فتح الموقع على جهاز اختر الوضع الداكن فيه.
   الافتراضي للموقع: الوضع الداكن (الجميل مع هوية الودجت) — وتفضيلاتك تُحفظ. */
(function () {
  try {
    var stored = window.localStorage ? window.localStorage.getItem('kawkap_dark') : null;
    if (stored !== '0') document.documentElement.classList.add('dark');
  } catch (e) {
    /* التخزين محجوب: نكمل بالوضع الداكن الافتراضي */
    document.documentElement.classList.add('dark');
  }
})();
