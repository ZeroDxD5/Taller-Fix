/* TallerFix PWA — Pure Offline-First Workshop Manager (iOS Safari + Desktop) */
(function (root) {
  'use strict';

  const STORAGE_KEY = 'tallerfix_pwa_state_v1';
  const TUTORIAL_STORAGE_KEY = 'tutorial_completado';

  const TUTORIAL_STEPS = [
    {
      badge: 'Paso 1 · Órdenes',
      title: 'Bienvenida y Órdenes',
      description:
        'Gestiona tu taller en un solo lugar. Crea órdenes de reparación con código único, datos del cliente, fecha de entrega y precio.',
      highlights: ['Código único automático ORD-XXXX', 'Autocompletado de clientes frecuentes', 'Estado de pago, seña y saldo restante'],
      icon: '🔧',
      accentBg: '#DBEAFE',
      accentColor: '#1D4ED8'
    },
    {
      badge: 'Paso 2 · Recepción',
      title: 'Chequeo de Recepción',
      description:
        'Evita reclamos marcando el estado de pantalla, carga, cámaras y audio al recibir el equipo, además de guardar el PIN o patrón de desbloqueo.',
      highlights: ['Checklist interactivo de 8 puntos', 'PIN o contraseña de desbloqueo', 'Patrón táctil 3x3 interactivo'],
      icon: '📋',
      accentBg: '#E0F2FE',
      accentColor: '#0369A1'
    },
    {
      badge: 'Paso 3 · Comunicación',
      title: 'Comprobantes y WhatsApp',
      description:
        'Envía comprobantes y avisos de estado por WhatsApp en un toque (con formato automático para Argentina) o genera etiquetas para el banco de trabajo.',
      highlights: ['Formato automático +549 para Argentina', 'Etiquetas imprimibles para el equipo', 'Garantía automática de 30 días'],
      icon: '💬',
      accentBg: '#D1FAE5',
      accentColor: '#128C7E'
    },
    {
      badge: 'Paso 4 · Herramientas',
      title: 'Inventario, Cotizador y Diagnóstico',
      description:
        'Controla tu stock de repuestos, compara precios entre proveedores web y consulta guías técnicas paso a paso para cada falla.',
      highlights: ['Descuento automático de stock al usar repuesto', 'Alertas visuales de stock bajo (0 o 1)', '16 guías técnicas 100% offline'],
      icon: '📦',
      accentBg: '#FEF3C7',
      accentColor: '#B45309'
    },
    {
      badge: 'Paso 5 · Administración',
      title: 'Caja, Reportes y Respaldo',
      description:
        'Lleva el control de tu ganancia neta, gastos diarios y exporta copias de seguridad (.json) desde Ajustes para nunca perder tus datos.',
      highlights: ['Saldo real en caja por día o mes', 'Reportes mensuales y Top 5 fallas/modelos', 'Respaldo .json compatible con Android'],
      icon: '📊',
      accentBg: '#DCFCE7',
      accentColor: '#047857'
    },
    {
      badge: 'Paso 6 · iPhone y Android',
      title: 'Instalar y Actualizar TallerFix',
      description:
        'Lleva tu taller a todos lados. En iPhone (Safari), toca Compartir → Agregar a inicio para usarlo sin internet. En Android, usa el botón superior de actualización para obtener nuevas mejoras.',
      highlights: [
        'En Safari (iPhone): toca Compartir → Agregar a inicio',
        'En Android: actualiza con el botón superior de actualización',
        'Sincroniza ambos dispositivos con respaldo .json'
      ],
      icon: '📲',
      accentBg: '#DBEAFE',
      accentColor: '#1D4ED8'
    }
  ];

  const WORKSHOP_TIPS = [
    {
      number: 1,
      title: 'Desconecta siempre la batería primero',
      message:
        'Antes de tocar pantalla, cámaras o subplaca, desconecta el flex de la batería para evitar cortos en líneas de backlight e imagen.'
    },
    {
      number: 2,
      title: 'Prueba módulos antes de pegar',
      message:
        'Prueba toda pantalla nueva conectada por fuera (sin quitar films ni sellos de garantía) durante unos minutos antes de aplicar pegamento.'
    },
    {
      number: 3,
      title: 'Máximo 2-3 mm en tapas de vidrio',
      message:
        'Al abrir tapas traseras con púa plástica, no la introduzcas más de 2-3 mm en los bordes para no cortar flex de huella, NFC o termistor.'
    },
    {
      number: 4,
      title: 'Revisa pelusa antes de cambiar el pin',
      message:
        'Antes de desoldar un puerto USB-C o Lightning que carga flojo, inspecciona el fondo con lupa: muchas veces es solo pelusa compactada.'
    },
    {
      number: 5,
      title: 'Protege micrófonos con cinta Kapton',
      message:
        'Cubre micrófonos MEMS, conectores plásticos y cámaras con cinta Kapton térmica antes de acercar la estación de aire caliente.'
    },
    {
      number: 6,
      title: 'Checklist completo en recepción',
      message:
        'Marca el estado de pantalla, cámaras, audio, carga y señal delante del cliente al recibir el equipo para evitar reclamos posteriores.'
    },
    {
      number: 7,
      title: 'Protocolo inmediato en equipos mojados',
      message:
        'Si entra un equipo mojado, no lo enciendas ni lo enchufes al cargador: desármalo rápido, desconecta batería y limpia con alcohol al 99%.'
    }
  ];

  const ORDER_STATUSES = [
    { key: 'RECIBIDO', label: 'Recibido', badgeClass: 'badge-recibido' },
    { key: 'EN_DIAGNOSTICO', label: 'En diagnóstico', badgeClass: 'badge-diagnostico' },
    { key: 'ESPERANDO_REPUESTO', label: 'Esperando repuesto', badgeClass: 'badge-repuesto' },
    { key: 'EN_REPARACION', label: 'En reparación', badgeClass: 'badge-reparacion' },
    { key: 'LISTO_PARA_ENTREGAR', label: 'Listo para entregar', badgeClass: 'badge-listo' },
    { key: 'ENTREGADO', label: 'Entregado', badgeClass: 'badge-entregado' }
  ];

  const CHECK_ITEMS = [
    { key: 'enciende', label: 'Enciende' },
    { key: 'pantalla', label: 'Pantalla' },
    { key: 'tactil', label: 'Táctil' },
    { key: 'senal_sim', label: 'Señal/SIM' },
    { key: 'carga', label: 'Carga' },
    { key: 'altavoz', label: 'Altavoz' },
    { key: 'microfono', label: 'Micrófono' },
    { key: 'camaras', label: 'Cámaras' }
  ];

  const CHECK_STATES = ['SIN_PROBAR', 'FUNCIONA', 'NO_FUNCIONA'];

  const PAYMENT_STATUSES = [
    { key: 'PENDIENTE', label: 'Pendiente de pago', badgeClass: 'badge-pay-pendiente' },
    { key: 'SENADO', label: 'Señado', badgeClass: 'badge-pay-senado' },
    { key: 'PAGADO_TOTAL', label: 'Pagado total', badgeClass: 'badge-pay-pagado' }
  ];

  const TAG_COLOR_OPTIONS = [
    { key: 'RED', label: 'Rojo' },
    { key: 'BLUE', label: 'Azul' },
    { key: 'CYAN', label: 'Celeste' },
    { key: 'AMBER', label: 'Ámbar' },
    { key: 'GREEN', label: 'Verde' },
    { key: 'PURPLE', label: 'Violeta' },
    { key: 'SLATE', label: 'Gris' }
  ];

  const DEFAULT_TAGS = [
    { id: 1, name: 'Urgente', colorOption: 'RED', createdAtMillis: 1764800000000 },
    { id: 2, name: 'Garantía', colorOption: 'BLUE', createdAtMillis: 1764800000000 },
    { id: 3, name: 'Equipo Mojado', colorOption: 'CYAN', createdAtMillis: 1764800000000 },
    { id: 4, name: 'Cliente VIP', colorOption: 'AMBER', createdAtMillis: 1764800000000 },
    { id: 5, name: 'Falta Seña', colorOption: 'PURPLE', createdAtMillis: 1764800000000 }
  ];

  const WARRANTY_TEXT =
    'Garantía de 30 días sobre la reparación realizada. No cubre humedad, golpes ni sellos rotos.';

  const OWNERSHIP_DECLARATION_LABEL =
    'Cliente declara titularidad y conoce sus claves de Google/iCloud';

  const OWNERSHIP_FRP_DISCLAIMER_TEXT =
    'Nota: El cliente declara ser titular del equipo. El taller no se responsabiliza por bloqueos de cuentas personales (Google/iCloud) olvidadas tras actualizaciones o restablecimientos.';

  const GOOGLE_ACCOUNT_RECOVERY_URL = 'https://accounts.google.com/signin/recovery';

  const FRP_RECOVERY_STEPS = [
    {
      stepNumber: 1,
      shortTitle: 'PIN / Patrón',
      title: 'Paso 1: Desbloqueo con PIN o Patrón anterior',
      badge: 'Validación en pantalla',
      summary:
        'En la pantalla de verificación de cuenta Google (FRP) tras un restablecimiento, se puede validar la titularidad con el PIN o patrón previo sin necesitar la contraseña del correo.',
      details: [
        'Conecta el equipo a Wi-Fi estable y avanza hasta la pantalla "Verifica tu cuenta" / "Se restableció este dispositivo".',
        'Toca "Usar mi cuenta de Google en su lugar" o busca debajo del campo de correo el enlace "Usar mi PIN/Patrón en su lugar".',
        'Pídele al cliente que ingrese el PIN, patrón o contraseña de pantalla que usaba antes del formateo (verifica si figura en la orden).',
        'En iPhone/iPad con Apple ID y 2FA activa, toca "Desbloquear con código" e ingresa el código anterior del equipo.'
      ]
    },
    {
      stepNumber: 2,
      shortTitle: 'Recuperación SMS',
      title: 'Paso 2: Recuperación oficial por SMS o correo alternativo',
      badge: 'Google Account Recovery',
      summary:
        'Si el cliente no recuerda el PIN previo ni su clave, restablece el acceso de forma oficial desde otro equipo usando su chip SIM activo o correo de respaldo.',
      details: [
        'Coloca el chip SIM del cliente temporalmente en otro teléfono funcional para poder recibir el SMS de verificación.',
        'Abre el enlace oficial "Abrir Recuperación de Google" desde una PC/celular auxiliar o envíalo por WhatsApp al cliente.',
        'Ingresa el correo vinculado o teléfono del titular y completa la verificación por SMS o correo alternativo.',
        'Anota la nueva contraseña junto al cliente antes de continuar.'
      ],
      hasGoogleRecoveryActions: true
    },
    {
      stepNumber: 3,
      shortTitle: 'Alerta 24 horas',
      title: 'Paso 3: Alerta de seguridad de 24 horas',
      badge: 'Regla crítica post-cambio',
      summary:
        'Google bloquea temporalmente el inicio de sesión en equipos recién formateados cuando la contraseña acaba de modificarse.',
      highlightWarning:
        'AVISO OBLIGATORIO DE 24 HORAS: Si el cliente acaba de cambiar la contraseña de Google, debe esperar 24 horas antes de intentar iniciar sesión en el equipo formateado.',
      details: [
        'Indica al cliente que tras cambiar o restablecer la contraseña NO debe intentar iniciar sesión de inmediato en el equipo formateado.',
        'Debe esperar 24 horas completas (en algunos modelos 48–72 h) sin reintentos fallidos que reinicien el bloqueo.',
        'Pasadas las 24 horas, conectar el equipo a Wi-Fi e ingresar la nueva clave.'
      ]
    },
    {
      stepNumber: 4,
      shortTitle: 'Soporte oficial',
      title: 'Paso 4: Soporte oficial de marca',
      badge: 'Documentación titular',
      summary:
        'Si no hay acceso al PIN previo, al chip SIM ni al correo alternativo, solo el soporte oficial de la marca puede validar la propiedad y retirar el bloqueo.',
      details: [
        'Reúne la documentación obligatoria del titular: Factura de compra original (con modelo e IMEI/Serie) + DNI del titular.',
        'Comprueba que el IMEI de la bandeja SIM o etiqueta coincida con la factura antes de derivar.'
      ],
      brandSupportItems: [
        {
          brand: 'Requisitos indispensables',
          detail: 'Factura de compra original + DNI del titular (y caja original con IMEI si la conserva).'
        },
        {
          brand: 'Samsung',
          detail: 'Centros de Servicio Autorizados Samsung o soporte oficial desde Samsung Members / web oficial.'
        },
        {
          brand: 'Motorola',
          detail: 'Centros autorizados Motorola / soporte oficial Lenovo presentando factura original + DNI.'
        },
        {
          brand: 'Xiaomi',
          detail: 'Soporte oficial Xiaomi / cuenta Mi (i.mi.com) para recuperación de Mi Account con comprobante de compra.'
        },
        {
          brand: 'Apple (iPhone / iPad)',
          detail: 'Solicitud de retiro de Bloqueo de Activación en soporte oficial Apple (al-support.apple.com) con factura original.'
        }
      ]
    }
  ];

  // ==================== WhatsApp Argentina (+549) Formatter ====================
  function removeArgentine15Prefix(local) {
    if (local.length === 12) {
      if (local.startsWith('11') && local.slice(2, 4) === '15') {
        return '11' + local.slice(4);
      }
      const isInterior =
        (local[0] === '2' && local[1] >= '2' && local[1] <= '9') ||
        (local[0] === '3' && local[1] >= '3' && local[1] <= '8');
      if (isInterior) {
        if (local.slice(3, 5) === '15') return local.slice(0, 3) + local.slice(5);
        if (local.slice(4, 6) === '15') return local.slice(0, 4) + local.slice(6);
      }
    }
    return local;
  }

  function isLikelyForeignNumber(digits) {
    if (digits.length > 11) return true;
    if (digits.length === 11) {
      if (digits.startsWith('1') && !digits.startsWith('11')) return true;
      const prefixes = ['55', '56', '591', '595', '598', '51', '52', '53', '57', '58', '593', '34', '39', '44', '49'];
      if (prefixes.some((p) => digits.startsWith(p))) return true;
    }
    return false;
  }

  function formatearTelefonoWhatsApp(telefonoRaw) {
    const trimmed = String(telefonoRaw || '').trim();
    const afterPlus = trimmed.startsWith('+') ? trimmed.slice(1).trimStart() : '';
    const hasExplicitForeignPlus = trimmed.startsWith('+') && !afterPlus.startsWith('54');

    const rawDigits = trimmed.replace(/\D+/g, '');
    if (!rawDigits) return '';

    const digits = rawDigits.replace(/^0+/, '');
    if (!digits) return '';

    if (hasExplicitForeignPlus) return digits;

    if (digits.startsWith('54')) {
      const after54 = digits.slice(2).replace(/^0+/, '');
      if (!after54) return digits;
      const localDigits = after54.startsWith('9') ? after54.slice(1) : after54;
      const cleanedLocal = removeArgentine15Prefix(localDigits);
      return '549' + cleanedLocal;
    }

    const without15 = removeArgentine15Prefix(digits);
    if (without15 !== digits) {
      return '549' + without15;
    }

    if (isLikelyForeignNumber(digits)) {
      return digits;
    }

    if (digits.length === 10 || digits.startsWith('11')) {
      return '549' + digits;
    }

    return digits;
  }

  // ==================== Core Calculations & Helpers ====================
  function escapeHtml(str) {
    return String(str == null ? '' : str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function defaultReceptionCheck() {
    const obj = {};
    CHECK_ITEMS.forEach((item) => {
      obj[item.key] = 'SIN_PROBAR';
    });
    return obj;
  }

  function generateOrderCode(existingCodes) {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
    const set = new Set(existingCodes || []);
    for (let attempt = 0; attempt < 50; attempt++) {
      let suffix = '';
      for (let i = 0; i < 4; i++) {
        suffix += chars[Math.floor(Math.random() * chars.length)];
      }
      const code = 'ORD-' + suffix;
      if (!set.has(code)) return code;
    }
    return 'ORD-' + Date.now().toString(36).toUpperCase().slice(-4).padStart(4, '0');
  }

  function computePaymentMetrics(order) {
    const total = Math.max(0, Number(order.estimatedBudget) || 0);
    const rawAdv = Math.max(0, Number(order.advancePaymentAmount) || 0);
    if (order.paymentStatus === 'PAGADO_TOTAL') {
      return { advance: total, remaining: 0 };
    }
    if (order.paymentStatus === 'SENADO') {
      const adv = Math.min(rawAdv, total);
      return { advance: adv, remaining: Math.max(0, total - rawAdv) };
    }
    return { advance: 0, remaining: total };
  }

  function evaluateWarranty(deliveredAtMillis, nowMillis) {
    const now = nowMillis != null ? nowMillis : Date.now();
    const startOfDay = (ms) => {
      const d = new Date(ms);
      return new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime();
    };
    const elapsedDays = Math.max(0, Math.round((startOfDay(now) - startOfDay(deliveredAtMillis)) / 86400000));
    const remainingDays = 30 - elapsedDays;
    const expiresAtMillis = deliveredAtMillis + 30 * 86400000;
    if (remainingDays > 0) {
      return { active: true, remainingDays, daysExpired: 0, expiresAtMillis };
    }
    return { active: false, remainingDays: 0, daysExpired: Math.max(0, elapsedDays - 30), expiresAtMillis };
  }

  function isSameLocalDay(msA, msB) {
    const a = new Date(msA);
    const b = new Date(msB);
    return a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();
  }

  function isSameLocalMonthYear(ms, year, monthZeroBased) {
    const d = new Date(ms);
    return d.getFullYear() === year && d.getMonth() === monthZeroBased;
  }

  function isPendingStatus(status) {
    return status === 'RECIBIDO' || status === 'EN_DIAGNOSTICO' || status === 'ESPERANDO_REPUESTO' || status === 'EN_REPARACION';
  }

  function isCompletedOrReady(status) {
    return status === 'LISTO_PARA_ENTREGAR' || status === 'ENTREGADO';
  }

  function effectiveCompletionMillis(order) {
    if (order.status === 'ENTREGADO') {
      return order.deliveredAtMillis || order.updatedAtMillis || order.createdAtMillis;
    }
    return order.updatedAtMillis || order.createdAtMillis;
  }

  function extractFrequentClients(orders) {
    const sorted = [...(orders || [])].sort((a, b) => (b.createdAtMillis || 0) - (a.createdAtMillis || 0));
    const map = new Map();
    sorted.forEach((o) => {
      const name = String(o.clientName || '').trim();
      const phone = String(o.clientPhone || '').trim();
      if (!name && !phone) return;
      const digits = phone.replace(/\D+/g, '');
      const key = digits.length >= 6 ? 'p:' + digits : 'n:' + name.toLowerCase().replace(/\s+/g, ' ');
      if (!map.has(key)) {
        map.set(key, { clientName: name, clientPhone: phone, orderCount: 0, lastOrderMillis: o.createdAtMillis || 0 });
      }
      map.get(key).orderCount += 1;
    });
    return Array.from(map.values()).sort((a, b) => b.orderCount - a.orderCount || b.lastOrderMillis - a.lastOrderMillis);
  }

  function findClientSuggestions(clients, nameQuery, phoneQuery) {
    const nq = String(nameQuery || '').trim().toLowerCase().replace(/\s+/g, ' ');
    const pqRaw = String(phoneQuery || '').trim().toLowerCase();
    const pqDigits = pqRaw.replace(/\D+/g, '');
    if (nq.length < 2 && pqDigits.length < 3 && pqRaw.length < 3) return [];

    const exact = clients.some(
      (c) => c.clientName.toLowerCase().replace(/\s+/g, ' ') === nq && c.clientPhone.trim().toLowerCase() === pqRaw
    );
    if (exact) return [];

    return clients
      .filter((c) => {
        const nm = nq.length >= 2 && c.clientName.toLowerCase().replace(/\s+/g, ' ').includes(nq);
        const pm =
          (pqDigits.length >= 3 && c.clientPhone.replace(/\D+/g, '').includes(pqDigits)) ||
          (pqRaw.length >= 3 && c.clientPhone.toLowerCase().includes(pqRaw));
        return nm || pm;
      })
      .slice(0, 5);
  }

  function rankOrdersBy(orders, selector) {
    const buckets = new Map();
    (orders || []).forEach((order) => {
      const raw = String(selector(order) || '').trim().replace(/\s+/g, ' ');
      if (!raw) return;
      const key = raw.toLowerCase();
      if (!buckets.has(key)) {
        buckets.set(key, { counts: new Map(), count: 0, totalRevenue: 0 });
      }
      const b = buckets.get(key);
      b.count += 1;
      b.totalRevenue += Number(order.estimatedBudget) || 0;
      b.counts.set(raw, (b.counts.get(raw) || 0) + 1);
    });
    return Array.from(buckets.values())
      .map((b) => {
        let bestName = '';
        let bestCount = -1;
        b.counts.forEach((cnt, label) => {
          if (cnt > bestCount) {
            bestCount = cnt;
            bestName = label;
          }
        });
        return { name: bestName, count: b.count, totalRevenue: b.totalRevenue };
      })
      .sort((a, b) => b.count - a.count || b.totalRevenue - a.totalRevenue || a.name.localeCompare(b.name))
      .slice(0, 5);
  }

  function computeMonthlyReport(orders, cashMovements, year, monthZeroBased) {
    const completed = (orders || []).filter(
      (o) => isCompletedOrReady(o.status) && isSameLocalMonthYear(effectiveCompletionMillis(o), year, monthZeroBased)
    );
    const inMonth = (orders || []).filter(
      (o) =>
        isSameLocalMonthYear(o.createdAtMillis, year, monthZeroBased) ||
        (isCompletedOrReady(o.status) && isSameLocalMonthYear(effectiveCompletionMillis(o), year, monthZeroBased))
    );

    const totalBilled = completed.reduce((s, o) => s + (Number(o.estimatedBudget) || 0), 0);
    const totalPartCost = completed.reduce((s, o) => s + (Number(o.internalPartCost) || 0), 0);
    const netRepairProfit = totalBilled - totalPartCost;

    const monthMovements = (cashMovements || []).filter((m) => isSameLocalMonthYear(m.timestampMillis, year, monthZeroBased));
    const extraIncome = monthMovements
      .filter((m) => m.type === 'INGRESO_EXTRA')
      .reduce((s, m) => s + (Number(m.amount) || 0), 0);
    const workshopExpenses = monthMovements
      .filter((m) => m.type === 'EGRESO_GASTO')
      .reduce((s, m) => s + (Number(m.amount) || 0), 0);

    return {
      year,
      monthZeroBased,
      totalOrdersInMonth: inMonth.length,
      repairedAndDeliveredCount: completed.length,
      deliveredCount: completed.filter((o) => o.status === 'ENTREGADO').length,
      readyForPickupCount: completed.filter((o) => o.status === 'LISTO_PARA_ENTREGAR').length,
      totalBilled,
      totalPartCost,
      netRepairProfit,
      extraIncome,
      workshopExpenses,
      realCashBalance: netRepairProfit + extraIncome - workshopExpenses,
      monthTopIssues: rankOrdersBy(inMonth, (o) => o.reportedIssue),
      monthTopModels: rankOrdersBy(inMonth, (o) => o.deviceModel),
      allTimeTopIssues: rankOrdersBy(orders, (o) => o.reportedIssue),
      allTimeTopModels: rankOrdersBy(orders, (o) => o.deviceModel),
      monthCompletedOrders: [...completed].sort((a, b) => effectiveCompletionMillis(b) - effectiveCompletionMillis(a))
    };
  }

  function computeCashBalance(orders, cashMovements, filterMode, year, monthZeroBased, dayMillis) {
    const matches = (ms) => (filterMode === 'DIA' ? isSameLocalDay(ms, dayMillis) : isSameLocalMonthYear(ms, year, monthZeroBased));
    const completed = (orders || []).filter((o) => isCompletedOrReady(o.status) && matches(effectiveCompletionMillis(o)));
    const repairRevenue = completed.reduce((s, o) => s + (Number(o.estimatedBudget) || 0), 0);
    const repairPartCost = completed.reduce((s, o) => s + (Number(o.internalPartCost) || 0), 0);
    const repairNetProfit = repairRevenue - repairPartCost;

    const filteredMovements = (cashMovements || [])
      .filter((m) => matches(m.timestampMillis))
      .sort((a, b) => b.timestampMillis - a.timestampMillis);

    const extraIncome = filteredMovements
      .filter((m) => m.type === 'INGRESO_EXTRA')
      .reduce((s, m) => s + (Number(m.amount) || 0), 0);
    const workshopExpenses = filteredMovements
      .filter((m) => m.type === 'EGRESO_GASTO')
      .reduce((s, m) => s + (Number(m.amount) || 0), 0);

    return {
      filterMode,
      repairRevenue,
      repairPartCost,
      repairNetProfit,
      extraIncome,
      workshopExpenses,
      realCashBalance: repairNetProfit + extraIncome - workshopExpenses,
      movements: filteredMovements
    };
  }

  // ==================== Backup v3 Compatibility (Android <-> PWA) ====================
  function buildBackupPayload(stateData) {
    const now = Date.now();
    return {
      schemaVersion: 3,
      app: 'TallerFix',
      exportedAtMillis: now,
      totalOrders: stateData.orders.length,
      orders: stateData.orders.map((o) => ({
        orderCode: o.orderCode,
        createdAtMillis: o.createdAtMillis,
        clientName: o.clientName,
        clientPhone: o.clientPhone,
        deviceModel: o.deviceModel,
        reportedIssue: o.reportedIssue,
        estimatedDeliveryMillis: o.estimatedDeliveryMillis,
        estimatedBudget: Number(o.estimatedBudget) || 0,
        internalPartCost: Number(o.internalPartCost) || 0,
        receptionCheck: o.receptionCheck || defaultReceptionCheck(),
        status: o.status || 'RECIBIDO',
        repairNotes: o.repairNotes || '',
        updatedAtMillis: o.updatedAtMillis || o.createdAtMillis || now,
        unlockPinOrPassword: o.unlockPinOrPassword || '',
        unlockPattern: Array.isArray(o.unlockPattern) ? o.unlockPattern : [],
        photoPaths: Array.isArray(o.photoPaths) ? o.photoPaths : [],
        usedSparePartId: o.usedSparePartId || null,
        usedSparePartName: o.usedSparePartName || '',
        deliveredAtMillis: o.deliveredAtMillis != null ? o.deliveredAtMillis : null,
        labels: Array.isArray(o.labels)
          ? o.labels.map((l) => ({ name: l.name, colorOption: l.colorOption || 'BLUE' }))
          : [],
        paymentStatus: o.paymentStatus || 'PENDIENTE',
        advancePaymentAmount: Number(o.advancePaymentAmount) || 0,
        ownershipDeclared: o.ownershipDeclared !== false,
        clientSignatureBase64: stripSignatureDataUrlPrefix(o.clientSignatureBase64 || '')
      })),
      spareParts: stateData.spareParts.map((p) => ({
        name: p.name,
        compatibleModel: p.compatibleModel || '',
        stockQuantity: Math.max(0, parseInt(p.stockQuantity, 10) || 0),
        unitCost: Math.max(0, Number(p.unitCost) || 0),
        updatedAtMillis: p.updatedAtMillis || now
      })),
      workshopTags: stateData.workshopTags.map((t) => ({
        name: t.name,
        colorOption: t.colorOption || 'BLUE',
        createdAtMillis: t.createdAtMillis || now
      })),
      cashMovements: stateData.cashMovements.map((m) => ({
        type: m.type,
        category: m.category || '',
        description: m.description || '',
        amount: Math.max(0, Number(m.amount) || 0),
        timestampMillis: m.timestampMillis || now
      })),
      tarifario: (Array.isArray(stateData.tarifario) ? stateData.tarifario : []).map((t) => ({
        name: t.name || '',
        category: t.category || 'General',
        price: Math.max(0, Number(t.price) || 0),
        updatedAtMillis: t.updatedAtMillis || now
      }))
    };
  }

  function parseBackupPayload(rawJson) {
    if (!rawJson || !String(rawJson).trim()) {
      throw new Error('El archivo seleccionado está vacío.');
    }
    const parsed = JSON.parse(rawJson);
    if (!parsed || typeof parsed !== 'object') {
      throw new Error('El formato del respaldo JSON no es válido.');
    }
    if (parsed.app && parsed.app !== 'TallerFix' && (!Array.isArray(parsed.orders) || parsed.orders.length === 0)) {
      throw new Error('El archivo no corresponde a un respaldo de TallerFix.');
    }
    const validStatusKeys = new Set(ORDER_STATUSES.map((s) => s.key));
    const validPayKeys = new Set(PAYMENT_STATUSES.map((p) => p.key));
    const validColorKeys = new Set(TAG_COLOR_OPTIONS.map((c) => c.key));
    const now = Date.now();

    const orders = (Array.isArray(parsed.orders) ? parsed.orders : []).map((dto, idx) => {
      const code = String(dto.orderCode || '').trim().toUpperCase();
      if (!code) throw new Error('Hay una orden sin código en el respaldo.');
      const check = defaultReceptionCheck();
      if (dto.receptionCheck && typeof dto.receptionCheck === 'object') {
        Object.keys(dto.receptionCheck).forEach((k) => {
          if (k in check && CHECK_STATES.includes(dto.receptionCheck[k])) {
            check[k] = dto.receptionCheck[k];
          }
        });
      }
      const status = validStatusKeys.has(dto.status) ? dto.status : 'RECIBIDO';
      const updatedAt = Number(dto.updatedAtMillis) || Number(dto.createdAtMillis) || now;
      const deliveredAt =
        dto.deliveredAtMillis != null
          ? Number(dto.deliveredAtMillis)
          : status === 'ENTREGADO'
            ? updatedAt
            : null;
      const labels = Array.isArray(dto.labels)
        ? dto.labels
            .filter((l) => l && String(l.name || '').trim())
            .map((l) => ({
              name: String(l.name).trim(),
              colorOption: validColorKeys.has(l.colorOption) ? l.colorOption : 'BLUE'
            }))
        : [];
      return {
        id: now + idx + 1,
        orderCode: code,
        createdAtMillis: Number(dto.createdAtMillis) || now,
        clientName: String(dto.clientName || ''),
        clientPhone: String(dto.clientPhone || ''),
        deviceModel: String(dto.deviceModel || ''),
        reportedIssue: String(dto.reportedIssue || ''),
        estimatedDeliveryMillis: Number(dto.estimatedDeliveryMillis) || now + 86400000,
        estimatedBudget: Math.max(0, Number(dto.estimatedBudget) || 0),
        internalPartCost: Math.max(0, Number(dto.internalPartCost) || 0),
        receptionCheck: check,
        status,
        repairNotes: String(dto.repairNotes || ''),
        updatedAtMillis: updatedAt,
        unlockPinOrPassword: String(dto.unlockPinOrPassword || ''),
        unlockPattern: Array.isArray(dto.unlockPattern)
          ? dto.unlockPattern.filter((n) => Number.isInteger(n) && n >= 0 && n <= 8)
          : [],
        photoPaths: Array.isArray(dto.photoPaths) ? dto.photoPaths : [],
        usedSparePartId: dto.usedSparePartId || null,
        usedSparePartName: String(dto.usedSparePartName || ''),
        deliveredAtMillis: deliveredAt,
        labels,
        paymentStatus: validPayKeys.has(dto.paymentStatus) ? dto.paymentStatus : 'PENDIENTE',
        advancePaymentAmount: Math.max(0, Number(dto.advancePaymentAmount) || 0),
        ownershipDeclared: dto.ownershipDeclared !== false,
        clientSignatureBase64: stripSignatureDataUrlPrefix(dto.clientSignatureBase64 || dto.firma_base64 || '')
      };
    });

    const spareParts = (Array.isArray(parsed.spareParts) ? parsed.spareParts : []).map((dto, idx) => ({
      id: now + 10000 + idx,
      name: String(dto.name || '').trim(),
      compatibleModel: String(dto.compatibleModel || '').trim(),
      stockQuantity: Math.max(0, parseInt(dto.stockQuantity, 10) || 0),
      unitCost: Math.max(0, Number(dto.unitCost) || 0),
      updatedAtMillis: Number(dto.updatedAtMillis) || now
    }));

    const workshopTags = (Array.isArray(parsed.workshopTags) ? parsed.workshopTags : [])
      .filter((dto) => dto && String(dto.name || '').trim())
      .map((dto, idx) => ({
        id: now + 20000 + idx,
        name: String(dto.name).trim(),
        colorOption: validColorKeys.has(dto.colorOption) ? dto.colorOption : 'BLUE',
        createdAtMillis: Number(dto.createdAtMillis) || now
      }));

    const cashMovements = (Array.isArray(parsed.cashMovements) ? parsed.cashMovements : [])
      .filter((dto) => dto && (dto.type === 'INGRESO_EXTRA' || dto.type === 'EGRESO_GASTO'))
      .map((dto, idx) => ({
        id: now + 30000 + idx,
        type: dto.type,
        category: String(dto.category || 'General'),
        description: String(dto.description || ''),
        amount: Math.max(0, Number(dto.amount) || 0),
        timestampMillis: Number(dto.timestampMillis) || now
      }));

    const tarifario = Array.isArray(parsed.tarifario)
      ? parsed.tarifario
          .filter((dto) => dto && String(dto.name || '').trim())
          .map((dto, idx) => ({
            id: now + 40000 + idx,
            name: String(dto.name).trim(),
            category: String(dto.category || 'General').trim() || 'General',
            price: Math.max(0, Number(dto.price) || 0),
            updatedAtMillis: Number(dto.updatedAtMillis) || now
          }))
      : null;

    return { orders, spareParts, workshopTags, cashMovements, tarifario };
  }

  // ==================== WhatsApp Message Builders ====================
  function buildReceiptWhatsAppMessage(order, workshopName, currency) {
    const checkSummary = CHECK_ITEMS.map((item) => {
      const status = (order.receptionCheck && order.receptionCheck[item.key]) || 'SIN_PROBAR';
      const icon = status === 'FUNCIONA' ? '✅' : status === 'NO_FUNCIONA' ? '❌' : '⚪';
      const label = status === 'FUNCIONA' ? 'Funciona' : status === 'NO_FUNCIONA' ? 'No funciona' : 'Sin probar';
      return `• ${item.label}: ${icon} ${label}`;
    }).join('\n');

    const statusObj = ORDER_STATUSES.find((s) => s.key === order.status) || ORDER_STATUSES[0];
    const payObj = PAYMENT_STATUSES.find((p) => p.key === order.paymentStatus) || PAYMENT_STATUSES[0];
    const payMetrics = computePaymentMetrics(order);
    const fmtMoney = (v) => formatCurrency(v, currency);

    const lines = [
      `¡Hola ${order.clientName}! Te saludamos de *${workshopName || 'TallerFix'}* 📱🔧`,
      '',
      `*Comprobante de Orden:* ${order.orderCode}`,
      `*Fecha de ingreso:* ${formatDateTime(order.createdAtMillis)}`,
      `*Equipo:* ${order.deviceModel}`,
      `*Falla reportada:* ${order.reportedIssue}`,
      `*Estado actual:* ${statusObj.label}` + (order.repairNotes ? `\n*Trabajo realizado:* ${order.repairNotes}` : ''),
      '',
      '*Chequeo de recepción:*',
      checkSummary,
      '',
      `*Entrega estimada:* ${formatDate(order.estimatedDeliveryMillis)}`,
      `*Presupuesto total:* ${fmtMoney(order.estimatedBudget)}`,
      `*Estado de pago:* ${payObj.label}`
    ];
    if (order.paymentStatus === 'SENADO') {
      lines.push(`*Seña adelantada:* ${fmtMoney(payMetrics.advance)}`);
    }
    lines.push(`*Saldo restante a cobrar:* ${fmtMoney(payMetrics.remaining)}`);
    lines.push('');
    lines.push('*Garantía y Condiciones:*');
    lines.push(WARRANTY_TEXT);
    lines.push('');
    lines.push(OWNERSHIP_FRP_DISCLAIMER_TEXT);
    return lines.join('\n');
  }

  function buildRecoveryWhatsAppMessage(clientName, deviceModel) {
    const greeting = clientName && String(clientName).trim() ? `¡Hola ${String(clientName).trim()}!` : '¡Hola!';
    const devicePart = deviceModel && String(deviceModel).trim() ? ` de tu ${String(deviceModel).trim()}` : ' de tu equipo';
    return [
      `${greeting} Te enviamos el enlace oficial de Google para recuperar tu cuenta${devicePart} desde otro celular o PC:`,
      '',
      GOOGLE_ACCOUNT_RECOVERY_URL,
      '',
      'Pasos rápidos:',
      '1. Coloca tu chip SIM en otro teléfono para recibir el código por SMS (o usa tu correo alternativo).',
      '2. Restablece tu contraseña desde ese enlace oficial.',
      '3. Importante: si cambiaste la contraseña recién, espera 24 horas antes de iniciar sesión en el equipo formateado.'
    ].join('\n');
  }

  function buildStatusWhatsAppMessage(order, currency) {
    const payMetrics = computePaymentMetrics(order);
    const fmtMoney = (v) => formatCurrency(v, currency);

    switch (order.status) {
      case 'RECIBIDO':
      case 'EN_DIAGNOSTICO':
      case 'EN_REPARACION':
        return `Hola ${order.clientName}, te informamos que tu ${order.deviceModel} (Orden #${order.orderCode}) ya está siendo revisado en nuestro taller.`;
      case 'ESPERANDO_REPUESTO':
        return `Hola ${order.clientName}, ya gestionamos el repuesto para tu ${order.deviceModel} (Orden #${order.orderCode}). Te avisamos apenas llegue.`;
      case 'LISTO_PARA_ENTREGAR': {
        let payText = `El total es ${fmtMoney(order.estimatedBudget)}.`;
        if (order.paymentStatus === 'PAGADO_TOTAL') {
          payText = `El total (${fmtMoney(order.estimatedBudget)}) ya figura pagado.`;
        } else if (order.paymentStatus === 'SENADO') {
          payText = `El total es ${fmtMoney(order.estimatedBudget)} (seña ${fmtMoney(payMetrics.advance)}, saldo restante a abonar: ${fmtMoney(payMetrics.remaining)}).`;
        }
        return `Hola ${order.clientName}, ¡buenas noticias! Tu ${order.deviceModel} (Orden #${order.orderCode}) ya está reparado y probado. ${payText} ¡Te esperamos para retirarlo!`;
      }
      case 'ENTREGADO':
        return `Hola ${order.clientName}, gracias por retirar tu ${order.deviceModel} (Orden #${order.orderCode}). Recuerda que cuentas con 30 días de garantía sobre la reparación realizada.`;
      default:
        return `Hola ${order.clientName}, consulta sobre tu orden ${order.orderCode}.`;
    }
  }

  // ==================== Digital Signature, Public Tracking & Budget Calculator Helpers ====================
  const DEFAULT_WEB_TRACKING_BASE_URL = 'https://zerodxd5.github.io/Taller-Fix/';
  const CUSTOM_FEE_RATES_STORAGE_KEY = 'tallerfix_budget_fee_rates_v1';
  const PUBLIC_TRACKING_STEPS = ['Recibido', 'En diagnóstico', 'En reparación', 'Listo para retirar', 'Entregado'];

  const DEFAULT_PAYMENT_CALCULATOR_PRESETS = [
    { id: 'efectivo_transferencia', label: 'Efectivo / Transferencia', defaultFeePercent: 0, installments: 1 },
    { id: 'debito_qr', label: 'Débito / QR', defaultFeePercent: 3.5, installments: 1 },
    { id: 'credito_1', label: 'Mercado Pago / Crédito 1 cuota', defaultFeePercent: 6.5, installments: 1 },
    { id: 'cuotas_3', label: '3 cuotas', defaultFeePercent: 18, installments: 3 },
    { id: 'cuotas_6', label: '6 cuotas', defaultFeePercent: 30, installments: 6 },
    { id: 'cuotas_12', label: '12 cuotas', defaultFeePercent: 48, installments: 12 }
  ];

  function stripSignatureDataUrlPrefix(raw) {
    const clean = String(raw || '').trim();
    if (!clean) return '';
    return clean.replace(/^data:image\/[a-zA-Z0-9+.-]+;base64,/i, '').trim();
  }

  function toSignatureDataUrl(raw) {
    const clean = String(raw || '').trim();
    if (!clean) return '';
    if (/^data:image\//i.test(clean)) return clean;
    return `data:image/png;base64,${clean}`;
  }

  function buildTrackingUrl(orderCode) {
    const cleanCode = String(orderCode || '').trim().toUpperCase();
    let base = DEFAULT_WEB_TRACKING_BASE_URL;
    if (typeof window !== 'undefined' && window.location && /^https?:$/i.test(window.location.protocol)) {
      base = `${window.location.origin}${window.location.pathname}`;
    }
    if (!cleanCode) return `${base}#seguimiento`;
    const sep = base.includes('?') ? '&' : '?';
    return `${base}${sep}orden=${encodeURIComponent(cleanCode)}`;
  }

  function buildTrackingLinkWhatsAppMessage(order, trackingUrl, workshopName) {
    const code = String((order && order.orderCode) || '').trim().toUpperCase();
    const client = String((order && order.clientName) || '').trim();
    const device = String((order && order.deviceModel) || '').trim() || 'tu equipo';
    const greeting = client ? `¡Hola ${client}!` : '¡Hola!';
    const url = trackingUrl || buildTrackingUrl(code);
    return [
      `${greeting} Desde *${workshopName || 'TallerFix'}* te compartimos el link para consultar en vivo el estado de tu *${device}* (Orden *${code}*):`,
      '',
      url,
      '',
      'Ahí podrás ver el progreso, presupuesto y fecha estimada de entrega.'
    ].join('\n');
  }

  function mapStatusToPublicProgressStage(status) {
    switch (String(status || '').trim()) {
      case 'RECIBIDO':
        return 1;
      case 'EN_DIAGNOSTICO':
        return 2;
      case 'ESPERANDO_REPUESTO':
      case 'EN_REPARACION':
        return 3;
      case 'LISTO_PARA_ENTREGAR':
        return 4;
      case 'ENTREGADO':
        return 5;
      default:
        return 1;
    }
  }

  function filterPublicOrderData(rowOrOrder) {
    if (!rowOrOrder || typeof rowOrOrder !== 'object') return null;
    const orderCode = String(rowOrOrder.order_code != null ? rowOrOrder.order_code : rowOrOrder.orderCode || '')
      .trim()
      .toUpperCase();
    if (!orderCode) return null;
    const deviceModel = String(
      rowOrOrder.device_model != null ? rowOrOrder.device_model : rowOrOrder.deviceModel || ''
    ).trim();
    const statusRaw = String(rowOrOrder.status || 'RECIBIDO').trim();
    const statusObj = ORDER_STATUSES.find((s) => s.key === statusRaw) || ORDER_STATUSES[0];
    const reportedIssue = String(
      rowOrOrder.reported_issue != null ? rowOrOrder.reported_issue : rowOrOrder.reportedIssue || ''
    ).trim();
    const estimatedBudget = Math.max(
      0,
      Number(rowOrOrder.estimated_budget != null ? rowOrOrder.estimated_budget : rowOrOrder.estimatedBudget) || 0
    );
    const paymentStatusRaw = String(
      rowOrOrder.payment_status != null ? rowOrOrder.payment_status : rowOrOrder.paymentStatus || 'PENDIENTE'
    ).trim();
    const payObj = PAYMENT_STATUSES.find((p) => p.key === paymentStatusRaw) || PAYMENT_STATUSES[0];
    const advancePaymentAmount = Math.max(
      0,
      Number(
        rowOrOrder.advance_payment_amount != null
          ? rowOrOrder.advance_payment_amount
          : rowOrOrder.advancePaymentAmount
      ) || 0
    );
    const payMetrics = computePaymentMetrics({
      estimatedBudget,
      paymentStatus: payObj.key,
      advancePaymentAmount
    });
    const createdAtMillis =
      Number(rowOrOrder.created_at_millis != null ? rowOrOrder.created_at_millis : rowOrOrder.createdAtMillis) || null;
    const estimatedDeliveryMillis =
      Number(
        rowOrOrder.estimated_delivery_millis != null
          ? rowOrOrder.estimated_delivery_millis
          : rowOrOrder.estimatedDeliveryMillis
      ) || null;

    return {
      orderCode,
      deviceModel,
      status: statusObj.key,
      statusLabel: statusObj.label,
      progressStage: mapStatusToPublicProgressStage(statusObj.key),
      waitingPartNote: statusObj.key === 'ESPERANDO_REPUESTO' ? 'Esperando repuesto en taller' : '',
      reportedIssue,
      estimatedBudget,
      paymentStatus: payObj.key,
      paymentLabel: payObj.label,
      remainingBalance: payMetrics.remaining,
      createdAtMillis,
      estimatedDeliveryMillis
    };
  }

  function parseInitialTrackingRoute(searchStr, hashStr) {
    const search = String(searchStr || '');
    const hash = String(hashStr || '');
    let orderCode = '';
    try {
      const params = new URLSearchParams(search.startsWith('?') ? search.slice(1) : search);
      const qOrder = params.get('orden') || params.get('order') || '';
      if (qOrder) orderCode = String(qOrder).trim().toUpperCase();
    } catch (_e) {
      // Ignore malformed query string
    }
    const cleanHash = hash.replace(/^#/, '').trim();
    if (!orderCode && cleanHash.toLowerCase().startsWith('orden=')) {
      orderCode = decodeURIComponent(cleanHash.slice(6)).trim().toUpperCase();
    }
    const isTrackingRoute =
      Boolean(orderCode) || cleanHash.toLowerCase() === 'seguimiento' || cleanHash.toLowerCase().startsWith('seguimiento?');
    return {
      isTrackingRoute,
      orderCode
    };
  }

  function calculateBudgetWithFees(input) {
    const src = input && typeof input === 'object' ? input : {};
    const partCost = Math.max(0, Number(src.partCost) || 0);
    const laborCost = Math.max(0, Number(src.laborCost) || 0);
    const feePercent = Math.min(95, Math.max(0, Number(src.feePercent) || 0));
    const installments = Math.max(1, parseInt(src.installments, 10) || 1);
    const netWorkshopTarget = Math.round((partCost + laborCost) * 100) / 100;
    const multiplier = 1 - feePercent / 100;
    const rawTotal = multiplier > 0 ? netWorkshopTarget / multiplier : netWorkshopTarget;
    const totalToCharge = Math.max(0, Math.round(rawTotal * 100) / 100);
    const estimatedCommissionFee = Math.max(0, Math.round((totalToCharge - netWorkshopTarget) * 100) / 100);
    const installmentAmount = Math.max(0, Math.round((totalToCharge / installments) * 100) / 100);
    return {
      partCost,
      laborCost,
      feePercent,
      installments,
      netWorkshopTarget,
      totalToCharge,
      installmentAmount,
      estimatedCommissionFee,
      cleanNetProfit: laborCost
    };
  }

  function buildBudgetQuoteWhatsAppMessage(input) {
    const src = input && typeof input === 'object' ? input : {};
    const title = String(src.deviceOrRepairTitle || '').trim() || 'tu reparación';
    const paymentLabel = String(src.paymentLabel || 'Efectivo / Transferencia').trim();
    const cur = src.currency || '$';
    const res = src.result || calculateBudgetWithFees({});
    const lines = [
      `¡Hola! Te pasamos el presupuesto estimado para *${title}* en *TallerFix* 📱🔧`,
      '',
      `*Forma de pago:* ${paymentLabel}`,
      `*Total final:* ${formatCurrency(res.totalToCharge, cur)}`
    ];
    if (res.installments > 1) {
      lines.push(`*Cuotas:* ${res.installments} cuotas de ${formatCurrency(res.installmentAmount, cur)}`);
    }
    lines.push('');
    lines.push('¿Confirmamos para avanzar con el trabajo?');
    return lines.join('\n');
  }

  // ==================== Formatters ====================
  function formatCurrency(val, symbol) {
    const cur = symbol || '$';
    const num = Number(val) || 0;
    return cur + num.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }

  function formatDate(ms) {
    if (!ms) return '-';
    return new Date(ms).toLocaleDateString('es-AR', { day: '2-digit', month: '2-digit', year: 'numeric' });
  }

  function formatDateTime(ms) {
    if (!ms) return '-';
    return new Date(ms).toLocaleString('es-AR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  function toDateInputValue(ms) {
    const d = new Date(ms || Date.now());
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  function fromDateInputValue(str) {
    if (!str) return Date.now();
    const parts = str.split('-').map(Number);
    if (parts.length !== 3) return Date.now();
    return new Date(parts[0], parts[1] - 1, parts[2], 18, 0, 0).getTime();
  }

  function formatMonthYear(year, monthZeroBased) {
    const label = new Date(year, monthZeroBased, 1).toLocaleDateString('es-AR', { month: 'long', year: 'numeric' });
    return label.charAt(0).toUpperCase() + label.slice(1);
  }

  // ==================== Supabase Offline-First Cloud Sync & Account/VIP ====================
  const APP_VERSION = '1.9.0';
  const LAST_SEEN_VERSION_STORAGE_KEY = 'last_seen_version';
  const AI_ENGINE_SETTINGS_STORAGE_KEY = 'tallerfix_ai_engine_settings_v1';
  const DEFAULT_OLLAMA_BASE_URL = 'http://192.168.1.100:11434';
  const WEB_OFFLINE_MODELS = [
    {
      id: 'Qwen2.5-0.5B-Instruct-q4f16_1-MLC',
      name: 'Qwen 2.5 0.5B (WebLLM WebGPU)',
      sizeLabel: '~380 MB',
      transformersId: 'onnx-community/Qwen2.5-0.5B-Instruct'
    },
    {
      id: 'Llama-3.2-1B-Instruct-q4f16_1-MLC',
      name: 'Llama 3.2 1B (WebLLM WebGPU)',
      sizeLabel: '~700 MB',
      transformersId: 'onnx-community/Llama-3.2-1B-Instruct'
    }
  ];
  const GEMINI_PHOTO_API_KEY_STORAGE_KEY = 'tallerfix_gemini_photo_api_key_v1';
  const GEMINI_PHOTO_MODEL = 'gemini-2.5-flash';
  const GEMINI_PHOTO_FALLBACK_MODEL = 'gemini-flash-latest';
  const GEMINI_FALLBACK_DEFAULT_MODELS = [
    'gemini-2.5-flash',
    'gemini-2.5-flash-lite',
    'gemini-2.0-flash',
    'gemini-1.5-flash',
    'gemini-flash-latest'
  ];
  const GOOGLE_AI_STUDIO_APIKEY_URL = 'https://aistudio.google.com/apikey';
  const CLOUD_SYNC_STORAGE_KEY = 'tallerfix_cloud_sync_v1';
  const AUTH_SESSION_STORAGE_KEY = 'tallerfix_auth_session_v1';
  const VIP_LICENSE_STORAGE_KEY = 'tallerfix_vip_license_v1';
  const VIP_TRIAL_STORAGE_KEY = 'tallerfix_vip_trial_v1';
  const VIP_TRIAL_DURATION_DAYS = 15;
  const VIP_TRIAL_DURATION_MILLIS = VIP_TRIAL_DURATION_DAYS * 86400000;
  const DEVICE_ID_STORAGE_KEY = 'tallerfix_device_id_v1';
  const TESTER_BETA_STORAGE_KEY = 'tallerfix_tester_beta_v1';
  const ADMIN_MASTER_PIN = ['2026', '99'].join('');
  const DEFAULT_SUPABASE_URL = 'https://cbhvchqjtqrlmvbcfbmh.supabase.co';
  const DEFAULT_TALLER_ID = 'mi_taller';
  const FREE_ACTIVE_ORDERS_LIMIT = 15;
  const TARIFARIO_CATEGORIES = [
    'Pantallas',
    'Energía y Carga',
    'Limpieza',
    'Software',
    'Diagnóstico',
    'Microsoldadura',
    'Audio y Cámaras',
    'General'
  ];
  const DEFAULT_TARIFARIO_ITEMS = [
    { name: 'Cambio de módulo / pantalla', category: 'Pantallas', price: 45000 },
    { name: 'Cambio de pin de carga', category: 'Energía y Carga', price: 18000 },
    { name: 'Cambio de batería', category: 'Energía y Carga', price: 25000 },
    { name: 'Limpieza por humedad / ultrasonido', category: 'Limpieza', price: 15000 },
    { name: 'Flasheo / Reinstalación de software', category: 'Software', price: 12000 },
    { name: 'Diagnóstico general', category: 'Diagnóstico', price: 5000 }
  ];
  const DEFAULT_VIP_WHATSAPP_NUMBER = '5491154703299';
  const DEFAULT_VIP_REQUEST_MESSAGE = 'Hola! Quiero solicitar un código de activación para TallerFix PRO / VIP.';
  const DEFAULT_WEB_SUPPLIERS = [
    { id: 'worldcell', name: 'World Cell', urlTemplate: 'https://www.worldcell.com.ar/search/?q={QUERY}', tag: 'Gremio AR' },
    { id: 'saracell', name: 'Sara Cell', urlTemplate: 'https://www.saracell.com.ar/search/?q={QUERY}', tag: 'Gremio AR' },
    { id: 'premiumcell', name: 'Premium Cell', urlTemplate: 'https://www.premiumcell.com.ar/search/?q={QUERY}', tag: 'Gremio AR' },
    { id: 'mercadolibre', name: 'MercadoLibre AR', urlTemplate: 'https://listado.mercadolibre.com.ar/{QUERY}', tag: 'Marketplace' }
  ];
  const REPORT_CATEGORIES = [
    'Error / Falla técnica',
    'Sugerencia de mejora',
    'Problema con mi cuenta o VIP'
  ];

  const FULL_SPOTLIGHT_TOUR_STEPS = [
    {
      id: 'full_new_order',
      tab: 'orders',
      selectors: ['#desktop-new-order-btn', '#mobile-new-order-btn'],
      badge: '1 · Recepción',
      title: 'Crear Orden de Reparación',
      description:
        'Toca "+ Nueva Orden" para cargar una boleta con código ORD-XXXX, checklist de recepción, patrón táctil 3x3 y declaración de propiedad.'
    },
    {
      id: 'full_status_whatsapp',
      tab: 'orders',
      selectors: ['#dashboard-search'],
      badge: '2 · Estados y WhatsApp',
      title: 'Buscador, Filtros y Avisos por WhatsApp',
      description:
        'Filtra tus reparaciones por estado o búscalas por cliente, modelo o código. Dentro de cada orden puedes actualizar el estado y avisar por WhatsApp en un toque.'
    },
    {
      id: 'full_budget_calculator',
      tab: 'orders',
      selectors: ['#dashboard-open-calc-btn'],
      badge: '3 · Presupuestos',
      title: 'Calculadora de Presupuestos y Cuotas',
      description:
        'Calcula precios finales para Efectivo, Transferencia, Débito, Mercado Pago o 3, 6 y 12 cuotas sin perder tu margen de ganancia.'
    },
    {
      id: 'full_client_signature',
      tab: 'orders',
      prepareStep: 'open_signature_preview',
      selectors: ['#form-open-sign-btn', '#form-signature-preview'],
      badge: '4 · Firma Digital',
      title: 'Firma del Cliente en Pantalla (PDF)',
      description:
        'Captura la firma digital del cliente con el dedo o mouse al recibir o entregar el equipo. Se guarda en la nube y sale impresa dentro del PDF.'
    },
    {
      id: 'full_public_tracking',
      tab: 'orders',
      prepareStep: 'open_tracking_link_or_btn',
      selectors: ['.tracking-link-box', '#dashboard-open-tracking-btn', '#topbar-track-order-btn'],
      badge: '5 · Modo Mostrador',
      title: 'Seguimiento Público para el Cliente',
      description:
        'Cada orden genera un link público para compartir por WhatsApp y también puedes consultar órdenes sin iniciar sesión desde "Consultar mi Reparación".'
    },
    {
      id: 'full_inventory_stock',
      tab: 'inventory',
      inventorySubTab: 'stock',
      selectors: ['#inv-add-btn'],
      badge: '6 · Repuestos',
      title: 'Stock de Repuestos',
      description:
        'Registra módulos, baterías y pines con su costo unitario. Recibe alertas cuando queda poca cantidad y descuéntalos al vincularlos a una orden.'
    },
    {
      id: 'full_tarifario',
      tab: 'inventory',
      inventorySubTab: 'tarifario',
      selectors: ['#tarifario-bulk-btn', '[data-inv-tab="tarifario"]'],
      badge: '7 · Tarifario',
      title: 'Tarifario de Precios y Ajuste %',
      description:
        'Administra tus precios estándar por servicio y aplica aumentos o descuentos porcentuales masivos cuando varían los costos.'
    },
    {
      id: 'full_hardware_test',
      tab: 'guides',
      guidesSubTab: 'diagnostics',
      selectors: ['#open-hardware-test-hub-btn'],
      badge: '8 · Diagnóstico',
      title: 'Test de Hardware y Guías Técnicas',
      description:
        'Prueba pantalla RGB, táctil 6x10, vibración, parlante 1kHz y micrófono directamente en el mostrador, además de consultar guías offline.'
    },
    {
      id: 'full_codes_imei',
      tab: 'guides',
      guidesSubTab: 'codes_imei',
      codesImeiInnerTab: 'codes',
      selectors: ['#codes-imei-hero-card', '[data-guides-subtab="codes_imei"]'],
      badge: '9 · Códigos e IMEI',
      title: 'Códigos Secretos e IMEI (ENACOM)',
      description:
        'Busca códigos de taller por marca (test hardware, batería, menú ingeniero) para copiar al instante y valida IMEIs de 15 dígitos con Luhn antes de consultar en ENACOM.'
    },
    {
      id: 'full_model_identifier',
      tab: 'guides',
      guidesSubTab: 'model_id',
      selectors: ['#model-identifier-hero-card', '[data-guides-subtab="model_id"]'],
      badge: '10 · Identificador',
      title: 'Identificador de Modelo (Código y Foto IA)',
      description:
        'Busca el modelo comercial exacto (4G vs 5G) desde el código técnico de la tapa trasera o bandeja SIM, o sube una foto para identificarlo con Gemini IA.'
    },
    {
      id: 'full_ai_assistant',
      tab: 'guides',
      guidesSubTab: 'ai_assistant',
      selectors: ['#ai-assistant-hero-card', '[data-guides-subtab="ai_assistant"]'],
      badge: '11 · Asistente IA',
      title: 'Asistente Técnico IA y Presupuestos WhatsApp',
      description:
        'Consulta fallas de hardware o software y redacta presupuestos profesionales para WhatsApp usando IA Offline en navegador, Ollama local en tu PC o Gemini Nube.'
    },
    {
      id: 'full_cashflow_reports',
      tab: 'reports',
      reportsSubTab: 'cash',
      selectors: ['[data-rep-tab="cash"]'],
      badge: '12 · Caja y Reportes',
      title: 'Caja, Gastos y Reportes Mensuales',
      description:
        'Controla el saldo real de tu caja registrando ingresos extra y gastos del taller, y visualiza estadísticas Top 5 y reportes imprimibles.'
    },
    {
      id: 'full_cloud_vip',
      tab: 'orders',
      selectors: ['#topbar-account-vip-btn', '#dashboard-account-vip-strip'],
      badge: '13 · Nube y VIP',
      title: 'Respaldo en la Nube y Prueba VIP',
      description:
        'Crea tu cuenta para sincronizar tus órdenes entre celular y PC en tiempo real, activa tu prueba VIP de 15 días o canjea un código de licencia.'
    },
    {
      id: 'full_settings',
      tab: 'settings',
      selectors: ['#open-tutorial-btn', '#settings-ai-engine-card', '#settings-feedback-card'],
      badge: '14 · Ajustes',
      title: 'Ajustes, Motor de IA y Tour Completo',
      description:
        'Elige tu motor de IA (Offline navegador, Ollama local o Gemini), exporta copias locales (.json), reporta fallas o reinicia este Tour Guiado cuando quieras.'
    }
  ];

  const WEB_CHANGELOG = [
    {
      version: '1.9.0',
      headline: 'IA Multi-Motor (Offline en navegador, Ollama Local y Gemini) + Asistente Técnico IA',
      fixes: [
        'Selector unificado en Ajustes para alternar entre IA Offline integrada, Ollama en la PC del taller o Gemini Nube sin límites ni bloqueos.',
        'Autodetección automática de modelos disponibles en Ollama (/api/tags) y Gemini (/v1beta/models) con respaldo /api/generate.'
      ],
      features: [
        'IA Offline en navegador mediante WebLLM / Transformers.js con descarga en caché y respaldo técnico inteligente sin conexión.',
        'Conexión directa a Ollama Local por red Wi-Fi (http://192.168.x.x:11434) para usar Llama, Qwen o DeepSeek locales sin costo.',
        'Nuevo Asistente Técnico IA en Guías y en cada Orden: chat guiado de fallas (cortos VBAT, mojado, no carga, EDL/DFU) y redactor de presupuestos para WhatsApp.'
      ],
      locationChanges: [
        {
          title: 'Asistente Técnico IA y Presupuestos WhatsApp',
          fromLocation: 'Redacción manual',
          toLocation: 'Guías → ✨ Asistente Técnico IA (y botón dentro del detalle de cada Orden)',
          targetAction: 'guides_ai_assistant'
        },
        {
          title: 'Selector de Motor de IA (Offline / Ollama / Gemini)',
          fromLocation: 'Solo API Key Gemini',
          toLocation: 'Ajustes → Inteligencia Artificial Multi-Motor',
          targetAction: 'settings_ai_engine'
        }
      ],
      tourSteps: [
        {
          id: 'wn_ai_assistant',
          tab: 'guides',
          guidesSubTab: 'ai_assistant',
          selectors: ['#ai-assistant-hero-card', '[data-guides-subtab="ai_assistant"]'],
          badge: 'Novedad 1 · Asistente IA',
          title: 'Asistente Técnico IA (Diagnóstico y WhatsApp)',
          description:
            'Consulta fallas de microsoldadura, cortos o carga y genera presupuestos listos para enviar por WhatsApp con tu motor de IA activo.'
        },
        {
          id: 'wn_ai_settings',
          tab: 'settings',
          selectors: ['#settings-ai-engine-card', '#open-tutorial-btn'],
          badge: 'Novedad 2 · Motor IA',
          title: 'Elige tu Motor de IA (Offline / Ollama / Gemini)',
          description:
            'Configura IA Offline en navegador (WebLLM / Transformers.js), Ollama Local en tu PC o Gemini Nube y reinicia el Tour cuando quieras.'
        },
        {
          id: 'wn_model_identifier',
          tab: 'guides',
          guidesSubTab: 'model_id',
          selectors: ['#model-identifier-hero-card', '[data-guides-subtab="model_id"]'],
          badge: 'Novedad 3 · Identificador',
          title: 'Identificador de Modelo (Código y Foto IA)',
          description:
            'Busca por código técnico (SM-A145M, XT2343, 23129, A2633) con ficha visual trasera o analiza una foto con Gemini.'
        },
        {
          id: 'wn_codes_imei',
          tab: 'guides',
          guidesSubTab: 'codes_imei',
          codesImeiInnerTab: 'codes',
          selectors: ['#codes-imei-hero-card', '[data-guides-subtab="codes_imei"]'],
          badge: 'Novedad 4 · Códigos e IMEI',
          title: 'Códigos Secretos e IMEI (ENACOM)',
          description:
            'Filtra códigos secretos por marca o función (test hardware, batería, ingeniero) y verifica IMEIs con Luhn antes de abrir ENACOM.'
        },
        {
          id: 'wn_public_tracking',
          tab: 'orders',
          prepareStep: 'open_tracking_link_or_btn',
          selectors: ['.tracking-link-box', '#dashboard-open-tracking-btn', '#topbar-track-order-btn'],
          badge: 'Novedad 5 · Mostrador',
          title: 'Seguimiento Público para Clientes',
          description:
            'Consulta cualquier orden sin iniciar sesión desde "Consultar mi Reparación" o comparte el link público de la orden por WhatsApp.'
        },
        {
          id: 'wn_client_signature',
          tab: 'orders',
          prepareStep: 'open_signature_preview',
          selectors: ['#form-open-sign-btn', '#form-signature-preview'],
          badge: 'Novedad 6 · Firma PDF',
          title: 'Firma del Cliente en Pantalla',
          description:
            'Captura la firma digital al recibir o entregar el equipo. Queda respaldada en la nube e impresa en el comprobante PDF.'
        },
        {
          id: 'wn_budget_calculator',
          tab: 'orders',
          selectors: ['#dashboard-open-calc-btn'],
          badge: 'Novedad 7 · Cuotas',
          title: 'Calculadora Rápida de Presupuestos',
          description:
            'Calcula comisiones de Mercado Pago, débito y 3/6/12 cuotas sin perder margen y envía la cotización por WhatsApp.'
        },
        {
          id: 'wn_vip_trial',
          tab: 'orders',
          selectors: ['#topbar-account-vip-btn', '#dashboard-account-vip-strip'],
          badge: 'Novedad 8 · 15 Días VIP',
          title: 'Prueba Gratuita VIP y Cuenta Nube',
          description:
            'Accede a 15 días de prueba VIP automática para respaldo en la nube, reportes mensuales y comparador de repuestos.'
        }
      ]
    },
    {
      version: '1.8.0',
      headline: 'Nuevo Identificador de Modelo por Código Técnico offline y Foto con Gemini IA',
      fixes: [
        'Botón "¿No sabés el modelo?" integrado dentro de Crear / Editar Orden para identificar el equipo sin salir de la boleta.',
        'Pestañas de Guías y Diagnóstico reorganizadas en cuadrícula 2×2 para acceder sin cortes a Guías, FRP, Códigos/IMEI e Identificar Modelo.'
      ],
      features: [
        'Base offline de códigos técnicos frecuentes (Samsung, Motorola, Xiaomi/Redmi/POCO e iPhone) con búsqueda con o sin guiones y diferencia 4G vs 5G.',
        'Identificación visual por foto (cámara o galería) con Gemini 2.5 Flash devolviendo los 3 modelos más probables y pistas de verificación.',
        'Nuevo campo opcional "API Key Gemini (Identificador por Foto)" en Ajustes con acceso directo a Google AI Studio.'
      ],
      locationChanges: [
        {
          title: 'Identificador de Modelo (Código y Foto IA)',
          fromLocation: 'Búsqueda manual',
          toLocation: 'Guías → Identificar Modelo (y botón dentro de Nueva Orden)',
          targetAction: 'guides_model_identifier'
        }
      ],
      tourSteps: [
        {
          id: 'wn_model_identifier',
          tab: 'guides',
          guidesSubTab: 'model_id',
          selectors: ['#model-identifier-hero-card', '[data-guides-subtab="model_id"]'],
          badge: 'Novedad 1 · Identificador',
          title: 'Identificador de Modelo (Código y Foto IA)',
          description:
            'Busca por código técnico (SM-A145M, XT2343, 23129, A2633) o analiza una foto trasera con Gemini 2.5 Flash y úsalo directo en una nueva orden.'
        },
        {
          id: 'wn_codes_imei',
          tab: 'guides',
          guidesSubTab: 'codes_imei',
          codesImeiInnerTab: 'codes',
          selectors: ['#codes-imei-hero-card', '[data-guides-subtab="codes_imei"]'],
          badge: 'Novedad 2 · Códigos e IMEI',
          title: 'Códigos Secretos e IMEI (ENACOM)',
          description:
            'Filtra códigos secretos por marca o función (test hardware, batería, ingeniero) y verifica IMEIs con Luhn antes de abrir ENACOM.'
        },
        {
          id: 'wn_public_tracking',
          tab: 'orders',
          prepareStep: 'open_tracking_link_or_btn',
          selectors: ['.tracking-link-box', '#dashboard-open-tracking-btn', '#topbar-track-order-btn'],
          badge: 'Novedad 3 · Mostrador',
          title: 'Seguimiento Público para Clientes',
          description:
            'Consulta cualquier orden sin iniciar sesión desde "Consultar mi Reparación" o comparte el link público de la orden por WhatsApp.'
        },
        {
          id: 'wn_client_signature',
          tab: 'orders',
          prepareStep: 'open_signature_preview',
          selectors: ['#form-open-sign-btn', '#form-signature-preview'],
          badge: 'Novedad 4 · Firma PDF',
          title: 'Firma del Cliente en Pantalla',
          description:
            'Captura la firma digital al recibir o entregar el equipo. Queda respaldada en la nube e impresa en el comprobante PDF.'
        },
        {
          id: 'wn_budget_calculator',
          tab: 'orders',
          selectors: ['#dashboard-open-calc-btn'],
          badge: 'Novedad 5 · Cuotas',
          title: 'Calculadora Rápida de Presupuestos',
          description:
            'Calcula comisiones de Mercado Pago, débito y 3/6/12 cuotas sin perder margen y envía la cotización por WhatsApp.'
        },
        {
          id: 'wn_vip_trial',
          tab: 'orders',
          selectors: ['#topbar-account-vip-btn', '#dashboard-account-vip-strip'],
          badge: 'Novedad 6 · 15 Días VIP',
          title: 'Prueba Gratuita VIP y Cuenta Nube',
          description:
            'Accede a 15 días de prueba VIP automática para respaldo en la nube, reportes mensuales y comparador de repuestos.'
        },
        {
          id: 'wn_settings_tour',
          tab: 'settings',
          selectors: ['#settings-gemini-api-card', '#open-tutorial-btn'],
          badge: 'Novedad 7 · Ayuda',
          title: 'API Key Gemini y Tour en Ajustes',
          description:
            'En Ajustes cargas tu API Key gratuita de Gemini para fotos IA o reinicias el Tour Guiado Completo cuando lo necesites.'
        }
      ]
    },
    {
      version: '1.7.0',
      headline: 'Tour Interactivo con Spotlight, Seguimiento Público, Firma Digital PDF y Calculadora de Cuotas',
      fixes: [
        'Tutorial estático reemplazado por un Tour Guiado Interactivo con spotlight que resalta cada botón en pantalla.',
        'Consultas REST a Supabase unificadas siempre con Anon Key fija y lectura segura de firma_base64.',
        'Sincronización y compatibilidad total de campos nuevos entre Web/PWA y Android.'
      ],
      features: [
        'Tour Guiado Interactivo (Spotlight) completo para toda la app y recorrido rápido de novedades.',
        'Modo Mostrador / Seguimiento Público (?orden=ORD-...): los clientes consultan su orden sin iniciar sesión.',
        'Firma Digital del Cliente en pantalla (recepción y entrega), guardada en la nube e incrustada en el PDF.',
        'Calculadora Rápida de Presupuestos y Cuotas (Efectivo, Débito, MP y 3/6/12 cuotas sin perder margen).',
        'Prueba Gratuita VIP de 15 días automática por dispositivo.'
      ],
      locationChanges: [
        {
          title: 'Tour Guiado Completo (Spotlight)',
          fromLocation: 'Modal estático de tutorial',
          toLocation: 'Ajustes → Iniciar Tour Guiado Completo',
          targetAction: 'settings_tutorial'
        },
        {
          title: 'Seguimiento Público y Calculadora de Cuotas',
          fromLocation: 'Herramientas externas',
          toLocation: 'Inicio (Accesos rápidos) y barra superior 🔍 Consultar',
          targetAction: 'orders'
        }
      ],
      tourSteps: [
        {
          id: 'wn_public_tracking',
          tab: 'orders',
          prepareStep: 'open_tracking_link_or_btn',
          selectors: ['.tracking-link-box', '#dashboard-open-tracking-btn', '#topbar-track-order-btn'],
          badge: 'Novedad 1 · Mostrador',
          title: 'Seguimiento Público para Clientes',
          description:
            'Consulta cualquier orden sin iniciar sesión desde "Consultar mi Reparación" o comparte el link público de la orden por WhatsApp.'
        },
        {
          id: 'wn_client_signature',
          tab: 'orders',
          prepareStep: 'open_signature_preview',
          selectors: ['#form-open-sign-btn', '#form-signature-preview'],
          badge: 'Novedad 2 · Firma PDF',
          title: 'Firma del Cliente en Pantalla',
          description:
            'Captura la firma digital al recibir o entregar el equipo. Queda respaldada en la nube e impresa en el comprobante PDF.'
        },
        {
          id: 'wn_budget_calculator',
          tab: 'orders',
          selectors: ['#dashboard-open-calc-btn'],
          badge: 'Novedad 3 · Cuotas',
          title: 'Calculadora Rápida de Presupuestos',
          description:
            'Calcula comisiones de Mercado Pago, débito y 3/6/12 cuotas sin perder margen y envía la cotización por WhatsApp.'
        },
        {
          id: 'wn_vip_trial',
          tab: 'orders',
          selectors: ['#topbar-account-vip-btn', '#dashboard-account-vip-strip'],
          badge: 'Novedad 4 · 15 Días VIP',
          title: 'Prueba Gratuita VIP y Cuenta Nube',
          description:
            'Accede a 15 días de prueba VIP automática para respaldo en la nube, reportes mensuales y comparador de repuestos.'
        },
        {
          id: 'wn_settings_tour',
          tab: 'settings',
          selectors: ['#open-tutorial-btn'],
          badge: 'Novedad 5 · Ayuda',
          title: 'Tour Guiado Completo en Ajustes',
          description:
            'Desde Ajustes puedes reiniciar este Tour Guiado Interactivo por todas las funciones de TallerFix cuando lo necesites.'
        }
      ]
    },
    {
      version: '1.5.0',
      headline: 'Mayor estabilidad en la nube, soporte directo y novedades guiadas',
      fixes: [
        'Corrección al leer campos JSON en órdenes desde Supabase (patrón de desbloqueo, etiquetas y checklist).',
        'Uso permanente de la Anon Key fija en consultas REST para evitar sesiones expiradas (HTTP 401).',
        'Lectura más estable de datos sincronizados entre Web/PWA y Android.'
      ],
      features: [
        'Informe automático de novedades y tour guiado interactivo tras cada actualización.',
        'Nueva zona "Reportar un problema o sugerencia" en Ajustes con aviso urgente por WhatsApp.',
        'Bloqueo anti-compartir de licencias VIP por dispositivo y generador rápido en Panel Administrador.'
      ],
      locationChanges: [
        {
          title: 'Configuración técnica de Supabase y Modo Tester',
          fromLocation: 'Ajustes generales (visible para todos)',
          toLocation: 'Ajustes → Acceso Administrador (PIN)',
          targetAction: 'settings_admin'
        },
        {
          title: 'Mi Cuenta TallerFix y Licencia VIP',
          fromLocation: 'Configuración técnica',
          toLocation: 'Botón superior Mi Cuenta y cabecera de Ajustes',
          targetAction: 'account_vip'
        },
        {
          title: 'Reportar fallas o sugerencias al desarrollador',
          fromLocation: 'Contacto externo',
          toLocation: 'Ajustes → Reportar un problema o sugerencia',
          targetAction: 'settings_feedback'
        }
      ],
      tourSteps: [
        {
          badge: 'Novedad 1 · Informe',
          title: 'Resumen de cada actualización',
          description:
            'Cada vez que TallerFix se actualice verás qué errores se corrigieron, qué funciones nuevas se agregaron y si alguna herramienta cambió de lugar.',
          targetAction: 'settings_whatsnew',
          targetLabel: 'Ver botón en Ajustes'
        },
        {
          badge: 'Novedad 2 · Ubicación',
          title: 'Ajustes técnicos protegidos por PIN',
          description:
            'Para mantener la pantalla limpia, la configuración de Supabase, el Modo Tester y el generador de códigos ahora están dentro de Acceso Administrador.',
          targetAction: 'settings_admin',
          targetLabel: 'Ir a Ajustes → Admin'
        },
        {
          badge: 'Novedad 3 · Soporte',
          title: 'Reporta problemas en un toque',
          description:
            'Desde Ajustes puedes enviar reportes de errores o sugerencias directo al desarrollador y avisar urgente por WhatsApp si lo necesitas.',
          targetAction: 'settings_feedback',
          targetLabel: 'Ir a Reportar problema'
        },
        {
          badge: 'Novedad 4 · Seguridad VIP',
          title: 'Cuenta y licencia vinculada al equipo',
          description:
            'Tu licencia VIP queda protegida y vinculada a tu cuenta y dispositivo para evitar accesos no autorizados.',
          targetAction: 'account_vip',
          targetLabel: 'Abrir Mi Cuenta / VIP'
        }
      ]
    }
  ];

  function normalizeVersionParts(version) {
    const cleaned = String(version || '')
      .trim()
      .replace(/^[vV]/, '')
      .split('-')[0]
      .split('+')[0];
    if (!cleaned) return [0];
    return cleaned.split('.').map((p) => {
      const digits = p.replace(/\D+/g, '');
      return digits ? parseInt(digits, 10) : 0;
    });
  }

  function isNewerVersion(candidateVersion, baselineVersion) {
    const a = normalizeVersionParts(candidateVersion);
    const b = normalizeVersionParts(baselineVersion);
    const len = Math.max(a.length, b.length);
    for (let i = 0; i < len; i++) {
      const av = a[i] || 0;
      const bv = b[i] || 0;
      if (av > bv) return true;
      if (av < bv) return false;
    }
    return false;
  }

  function shouldShowWhatsNewOnStartup(currentVersion, lastSeenVersion, tutorialCompleted) {
    if (!tutorialCompleted) return false;
    const cleanLastSeen = String(lastSeenVersion || '').trim();
    if (!cleanLastSeen) return true;
    return isNewerVersion(currentVersion, cleanLastSeen);
  }

  function parseReleaseNotesBody(bodyText) {
    const raw = String(bodyText || '').trim();
    if (!raw) return null;
    const fixes = [];
    const features = [];
    const locationChanges = [];
    let activeSection = 'features';
    raw.split(/\r?\n/).forEach((line) => {
      const trimmed = line.trim();
      if (!trimmed) return;
      const lower = trimmed.toLowerCase();
      if (lower.includes('arregl') || lower.includes('fix') || lower.includes('correg')) {
        activeSection = 'fixes';
        return;
      }
      if (lower.includes('ubicaci') || lower.includes('movi') || lower.includes('location')) {
        activeSection = 'locations';
        return;
      }
      if (lower.includes('novedad') || lower.includes('nueva') || lower.includes('feature') || lower.includes('agreg')) {
        activeSection = 'features';
        return;
      }
      const bullet = trimmed.replace(/^[-*•🔧✨📍]+\s*/, '').trim();
      if (!bullet || bullet.startsWith('#')) return;
      if (activeSection === 'fixes') {
        fixes.push(bullet);
      } else if (activeSection === 'locations') {
        const parts = bullet.split(/\s*->\s*/);
        if (parts.length === 2) {
          locationChanges.push({
            title: 'Cambio de ubicación',
            fromLocation: parts[0].replace(/^Antes estaba en\s*/i, '').trim(),
            toLocation: parts[1].replace(/^Ahora está en\s*/i, '').trim(),
            targetAction: 'settings_admin'
          });
        }
      } else {
        features.push(bullet);
      }
    });
    if (!fixes.length && !features.length && !locationChanges.length) return null;
    return { fixes, features, locationChanges };
  }

  function buildWhatsNewReport(currentVersion, remoteReleaseBody) {
    const cleanVer = String(currentVersion || APP_VERSION).trim().replace(/^[vV]/, '') || APP_VERSION;
    const base = WEB_CHANGELOG.find((entry) => entry.version === cleanVer) || WEB_CHANGELOG[0];
    const parsedRemote = parseReleaseNotesBody(remoteReleaseBody);
    return {
      version: cleanVer,
      headline: base.headline,
      fixes: parsedRemote && parsedRemote.fixes.length ? parsedRemote.fixes : base.fixes,
      features: parsedRemote && parsedRemote.features.length ? parsedRemote.features : base.features,
      locationChanges:
        parsedRemote && parsedRemote.locationChanges.length ? parsedRemote.locationChanges : base.locationChanges,
      tourSteps: base.tourSteps
    };
  }

  function buildProblemReportPayload(input) {
    const src = input && typeof input === 'object' ? input : {};
    const cleanUid = String(src.userId || '').trim();
    const cleanEmail = String(src.email || '').trim() || 'Invitado';
    const cleanCategory = String(src.categoria || REPORT_CATEGORIES[0]).trim() || REPORT_CATEGORIES[0];
    const cleanMsg = String(src.mensaje || '').trim();
    const cleanVer = String(src.versionApp || APP_VERSION).trim() || APP_VERSION;
    const cleanDevice = String(src.dispositivo || 'Web / PWA').trim() || 'Web / PWA';
    const payload = {
      email_usuario: cleanEmail,
      version_app: cleanVer,
      dispositivo: cleanDevice,
      categoria: cleanCategory,
      mensaje: cleanMsg
    };
    if (cleanUid) {
      payload.user_id = cleanUid;
    }
    return payload;
  }

  function buildSupabaseReportInsertRequest(config, payload) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/reportes_problemas`,
      options: {
        method: 'POST',
        headers: {
          Prefer: 'return=representation',
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          'Content-Type': 'application/json',
          Accept: 'application/json'
        },
        body: JSON.stringify(payload)
      }
    };
  }

  function buildSupabaseReportsFetchRequest(config) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/reportes_problemas?order=created_at.desc&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function resolveVipWhatsAppDigits(configuredTarget) {
    const raw = String(configuredTarget || '').trim();
    if (!raw || /^https?:\/\//i.test(raw)) return DEFAULT_VIP_WHATSAPP_NUMBER;
    const digits = raw.replace(/\D+/g, '');
    return digits.length >= 8 ? digits : DEFAULT_VIP_WHATSAPP_NUMBER;
  }

  function buildUrgentReportWhatsAppUrl(reportInfo, configuredVipTarget) {
    const info = reportInfo && typeof reportInfo === 'object' ? reportInfo : {};
    const phone = resolveVipWhatsAppDigits(configuredVipTarget);
    const lines = [
      '🚨 *Aviso urgente de soporte — TallerFix*',
      `• Versión: v${String(info.versionApp || APP_VERSION).trim()}`,
      `• Usuario: ${String(info.email || 'Invitado').trim()}`,
      `• Categoría: ${String(info.categoria || REPORT_CATEGORIES[0]).trim()}`,
      `• Detalle: ${String(info.mensaje || 'Necesito asistencia urgente con TallerFix.').trim()}`
    ];
    return `https://api.whatsapp.com/send?phone=${phone}&text=${encodeURIComponent(lines.join('\n'))}`;
  }

  function verifyAdminPin(pinInput) {
    return String(pinInput != null ? pinInput : '').trim() === ADMIN_MASTER_PIN;
  }

  function generateDeviceUuid() {
    if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
      return crypto.randomUUID();
    }
    if (typeof crypto !== 'undefined' && typeof crypto.getRandomValues === 'function') {
      const bytes = new Uint8Array(16);
      crypto.getRandomValues(bytes);
      bytes[6] = (bytes[6] & 0x0f) | 0x40;
      bytes[8] = (bytes[8] & 0x3f) | 0x80;
      const hex = Array.from(bytes, (b) => b.toString(16).padStart(2, '0')).join('');
      return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
    }
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
      const r = (Math.random() * 16) | 0;
      const v = c === 'x' ? r : (r & 0x3) | 0x8;
      return v.toString(16);
    });
  }

  function getOrCreateDeviceId() {
    try {
      if (typeof localStorage !== 'undefined') {
        const existing = String(localStorage.getItem(DEVICE_ID_STORAGE_KEY) || '').trim();
        if (existing) return existing;
        const created = generateDeviceUuid();
        localStorage.setItem(DEVICE_ID_STORAGE_KEY, created);
        return created;
      }
    } catch (_e) {
      // Ignore storage access errors
    }
    return generateDeviceUuid();
  }

  function defaultCloudSyncConfig() {
    return {
      supabaseUrl: DEFAULT_SUPABASE_URL,
      supabaseAnonKey: '',
      tallerId: DEFAULT_TALLER_ID,
      vipPurchaseUrl: '',
      lastSyncMillis: 0,
      lastSyncMessage: '',
      pending: {
        ordenes: {},
        repuestos: {},
        caja_movimientos: {},
        tarifario: {}
      }
    };
  }

  function normalizeCloudConfig(raw) {
    const base = defaultCloudSyncConfig();
    const src = raw && typeof raw === 'object' ? raw : {};
    const url = String(src.supabaseUrl != null ? src.supabaseUrl : base.supabaseUrl)
      .trim()
      .replace(/\/+$/, '');
    const key = String(src.supabaseAnonKey != null ? src.supabaseAnonKey : '').trim();
    const tallerId = String(src.tallerId != null ? src.tallerId : base.tallerId).trim() || DEFAULT_TALLER_ID;
    const vipPurchaseUrl = String(src.vipPurchaseUrl != null ? src.vipPurchaseUrl : '').trim();
    const p = src.pending && typeof src.pending === 'object' ? src.pending : {};
    return {
      supabaseUrl: url || DEFAULT_SUPABASE_URL,
      supabaseAnonKey: key,
      tallerId,
      vipPurchaseUrl,
      lastSyncMillis: Number(src.lastSyncMillis) || 0,
      lastSyncMessage: String(src.lastSyncMessage || ''),
      pending: {
        ordenes: p.ordenes && typeof p.ordenes === 'object' ? { ...p.ordenes } : {},
        repuestos: p.repuestos && typeof p.repuestos === 'object' ? { ...p.repuestos } : {},
        caja_movimientos: p.caja_movimientos && typeof p.caja_movimientos === 'object' ? { ...p.caja_movimientos } : {},
        tarifario: p.tarifario && typeof p.tarifario === 'object' ? { ...p.tarifario } : {}
      }
    };
  }

  function validateCloudConfig(config) {
    const cfg = normalizeCloudConfig(config);
    if (!cfg.supabaseUrl || (!cfg.supabaseUrl.startsWith('https://') && !cfg.supabaseUrl.startsWith('http://'))) {
      return 'La Supabase URL no es válida (debe iniciar con https://).';
    }
    if (!cfg.supabaseAnonKey) {
      return 'Falta la Supabase Anon Key. Pégala en Ajustes para sincronizar.';
    }
    return null;
  }

  function countActiveOrders(orders) {
    return (Array.isArray(orders) ? orders : []).filter((o) => o && o.status !== 'ENTREGADO').length;
  }

  function parseLicenseExpiryMillis(raw) {
    const clean = String(raw != null ? raw : '').trim();
    if (!clean) return null;
    if (/^\d+$/.test(clean)) {
      const numeric = Number(clean);
      if (numeric >= 1000000000 && numeric <= 9999999999) return numeric * 1000;
      return numeric;
    }
    if (/^\d{4}-\d{2}-\d{2}$/.test(clean)) {
      const parts = clean.split('-').map(Number);
      return new Date(parts[0], parts[1] - 1, parts[2], 23, 59, 59, 999).getTime();
    }
    const parsed = Date.parse(clean);
    return Number.isNaN(parsed) ? null : parsed;
  }

  function isLifetimeLicenseType(tipo) {
    const norm = String(tipo || '').trim().toUpperCase();
    return norm === 'DE_POR_VIDA' || norm === 'VITALICIA' || norm === 'LIFETIME';
  }

  function isVipActive(vipLicense, nowMillis) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    if (!vipLicense || !vipLicense.isVip || !String(vipLicense.codigo || '').trim()) return false;
    if (isLifetimeLicenseType(vipLicense.tipo)) return true;
    const expiry = vipLicense.fechaVencimientoMillis != null ? Number(vipLicense.fechaVencimientoMillis) : null;
    return expiry != null && expiry > now;
  }

  let testerBetaMode = false;
  let vipTrial = null;

  function parseTrialState(row, nowMillis) {
    if (!row || typeof row !== 'object') return null;
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    const startMs = parseLicenseExpiryMillis(
      row.fecha_inicio != null ? row.fecha_inicio : row.startedAtMillis
    ) || now;
    const endMs = parseLicenseExpiryMillis(
      row.fecha_fin != null ? row.fecha_fin : row.endsAtMillis
    ) || 0;
    return {
      hasRecord: true,
      deviceId: String(row.device_id != null ? row.device_id : row.deviceId || '').trim(),
      userId: String(row.user_id != null ? row.user_id : row.userId || '').trim(),
      startedAtMillis: startMs,
      endsAtMillis: endMs,
      lastCheckedAtMillis: now
    };
  }

  function isVipTrialActive(trialState, nowMillis) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    return Boolean(trialState && trialState.hasRecord && Number(trialState.endsAtMillis) > now);
  }

  function getTrialRemainingDays(trialState, nowMillis) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    if (!trialState || !trialState.hasRecord) return 0;
    const diff = Number(trialState.endsAtMillis) - now;
    if (diff <= 0) return 0;
    return Math.max(1, Math.ceil(diff / 86400000));
  }

  function getTrialBannerText(trialState, nowMillis) {
    const days = getTrialRemainingDays(trialState, nowMillis);
    const unit = days === 1 ? 'día' : 'días';
    return `Prueba Gratuita VIP Activa: te quedan ${days} ${unit}`;
  }

  function buildVipTrialInsertPayload(devId, uid, nowMillis) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    const end = now + VIP_TRIAL_DURATION_MILLIS;
    const cleanUid = String(uid || '').trim();
    const payload = {
      device_id: String(devId || '').trim(),
      fecha_inicio: new Date(now).toISOString(),
      fecha_fin: new Date(end).toISOString()
    };
    if (cleanUid) {
      payload.user_id = cleanUid;
    }
    return payload;
  }

  function buildSupabaseTrialFetchByDeviceRequest(config, devId) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/pruebas_vip?device_id=eq.${encodeURIComponent(String(devId || '').trim())}&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function buildSupabaseTrialFetchByUserRequest(config, uid) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/pruebas_vip?user_id=eq.${encodeURIComponent(String(uid || '').trim())}&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function buildSupabaseTrialCreateRequest(config, payload) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/pruebas_vip`,
      options: {
        method: 'POST',
        headers: {
          Prefer: 'return=representation',
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          'Content-Type': 'application/json',
          Accept: 'application/json'
        },
        body: JSON.stringify(payload)
      }
    };
  }

  function hasProAccess(vipLicense, betaEnabled, nowMillis, trialOverride) {
    const tester = betaEnabled !== undefined ? Boolean(betaEnabled) : Boolean(testerBetaMode);
    const trial = trialOverride !== undefined ? trialOverride : vipTrial;
    return tester || isVipActive(vipLicense, nowMillis) || isVipTrialActive(trial, nowMillis);
  }

  function getVipStatusSummary(vipLicense, activeOrdersCount, nowMillis, betaEnabled, trialOverride) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    const trial = trialOverride !== undefined ? trialOverride : vipTrial;
    if (isVipActive(vipLicense, now)) {
      const lifetime = isLifetimeLicenseType(vipLicense.tipo);
      return {
        isVip: true,
        isTrial: false,
        headline: 'TallerFix VIP Activo ✓',
        detail: lifetime
          ? 'Licencia De Por Vida'
          : `Vence el: ${formatDate(vipLicense.fechaVencimientoMillis)}`
      };
    }
    if (betaEnabled) {
      return {
        isVip: true,
        isTrial: false,
        headline: 'TallerFix VIP Activo ✓',
        detail: 'Modo Tester Beta activo'
      };
    }
    if (isVipTrialActive(trial, now)) {
      return {
        isVip: true,
        isTrial: true,
        headline: 'Prueba Gratuita VIP Activa ✓',
        detail: getTrialBannerText(trial, now)
      };
    }
    const isExpiredMonthly =
      vipLicense &&
      vipLicense.isVip &&
      !isLifetimeLicenseType(vipLicense.tipo) &&
      vipLicense.fechaVencimientoMillis != null &&
      Number(vipLicense.fechaVencimientoMillis) <= now;
    const isExpiredTrial = trial && trial.hasRecord && Number(trial.endsAtMillis) <= now;
    return {
      isVip: false,
      isTrial: false,
      headline: 'Plan Gratuito',
      detail: isExpiredMonthly
        ? `Licencia mensual vencida el ${formatDate(vipLicense.fechaVencimientoMillis)}`
        : isExpiredTrial
          ? `Prueba gratuita de 15 días vencida · ${Math.min(activeOrdersCount || 0, FREE_ACTIVE_ORDERS_LIMIT)}/${FREE_ACTIVE_ORDERS_LIMIT} órdenes activas gratis`
          : `${Math.min(activeOrdersCount || 0, FREE_ACTIVE_ORDERS_LIMIT)}/${FREE_ACTIVE_ORDERS_LIMIT} órdenes activas gratis`
    };
  }

  function canCreateNewOrder(orders, vipLicense, nowMillis, betaEnabled, trialOverride) {
    if (hasProAccess(vipLicense, betaEnabled, nowMillis, trialOverride)) return true;
    return countActiveOrders(orders) < FREE_ACTIVE_ORDERS_LIMIT;
  }

  function isAuthLoggedIn(authSession) {
    return Boolean(authSession && String(authSession.accessToken || '').trim() && String(authSession.userId || '').trim());
  }

  function validateLicenseRow(row, currentUserId, nowMillis, currentDeviceId) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    if (!row || typeof row !== 'object') {
      return { valid: false, reason: 'Código de licencia no encontrado.' };
    }
    const cleanCode = String(row.codigo || '').trim().toUpperCase();
    if (!cleanCode) {
      return { valid: false, reason: 'Código de licencia inválido.' };
    }
    if (row.activa !== true) {
      return { valid: false, reason: 'Esta licencia no está activa.' };
    }
    const cleanUid = String(currentUserId || '').trim();
    if (!cleanUid) {
      return { valid: false, reason: 'Inicia sesión en Mi Cuenta TallerFix para vincular la licencia.' };
    }
    const assignedUid = String(row.user_id != null ? row.user_id : row.userId || '').trim();
    if (assignedUid && assignedUid !== cleanUid) {
      return { valid: false, reason: 'Esta licencia ya está vinculada a otra cuenta de usuario.' };
    }
    const cleanDeviceId = String(currentDeviceId != null ? currentDeviceId : '').trim();
    const assignedDeviceId = String(row.device_id != null ? row.device_id : row.deviceId || '').trim();
    if (assignedDeviceId && assignedDeviceId !== cleanDeviceId) {
      return { valid: false, reason: 'Esta licencia ya está vinculada a otro dispositivo.' };
    }
    const normType = String(row.tipo || 'MENSUAL').trim().toUpperCase() || 'MENSUAL';
    if (isLifetimeLicenseType(normType)) {
      return {
        valid: true,
        license: {
          isVip: true,
          codigo: cleanCode,
          tipo: normType,
          fechaVencimientoMillis: null,
          linkedUserId: cleanUid,
          linkedDeviceId: cleanDeviceId || assignedDeviceId,
          validatedAtMillis: now
        }
      };
    }
    const expiryMillis = parseLicenseExpiryMillis(
      row.fecha_vencimiento != null ? row.fecha_vencimiento : row.fechaVencimiento
    );
    if (!expiryMillis) {
      return { valid: false, reason: 'La licencia mensual no tiene una fecha de vencimiento válida.' };
    }
    if (expiryMillis <= now) {
      return { valid: false, reason: `Esta licencia mensual venció el ${formatDate(expiryMillis)}.` };
    }
    return {
      valid: true,
      license: {
        isVip: true,
        codigo: cleanCode,
        tipo: 'MENSUAL',
        fechaVencimientoMillis: expiryMillis,
        linkedUserId: cleanUid,
        linkedDeviceId: cleanDeviceId || assignedDeviceId,
        validatedAtMillis: now
      }
    };
  }

  function pickBestActiveLicense(rows, currentUserId, nowMillis, currentDeviceId) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    const list = Array.isArray(rows) ? rows : [];
    const validOnes = list
      .map((r) => validateLicenseRow(r, currentUserId, now, currentDeviceId))
      .filter((res) => res.valid)
      .map((res) => res.license);
    if (validOnes.length === 0) return null;
    const lifetime = validOnes.find((l) => isLifetimeLicenseType(l.tipo));
    if (lifetime) return lifetime;
    return validOnes.sort((a, b) => (b.fechaVencimientoMillis || 0) - (a.fechaVencimientoMillis || 0))[0];
  }

  function buildVipPurchaseTargetUrl(configuredTarget) {
    const trimmed = String(configuredTarget || '').trim();
    if (/^https?:\/\//i.test(trimmed)) return trimmed;
    const digits = trimmed.replace(/\D+/g, '');
    const targetPhone = digits.length >= 8 ? digits : DEFAULT_VIP_WHATSAPP_NUMBER;
    const msg = encodeURIComponent(DEFAULT_VIP_REQUEST_MESSAGE);
    return `https://api.whatsapp.com/send?phone=${targetPhone}&text=${msg}`;
  }

  function parseFlexibleJsonValue(raw) {
    if (raw == null) return null;
    if (typeof raw !== 'string') return raw;
    const trimmed = raw.trim();
    if (!trimmed || trimmed.toLowerCase() === 'null') return null;
    try {
      return JSON.parse(trimmed);
    } catch (_e) {
      return trimmed;
    }
  }

  function parseFlexiblePattern(rawPattern) {
    const resolved = parseFlexibleJsonValue(rawPattern);
    if (resolved == null) return [];
    if (Array.isArray(resolved)) {
      return resolved
        .map((n) => (typeof n === 'number' ? Math.trunc(n) : parseInt(String(n).trim(), 10)))
        .filter((n) => Number.isInteger(n) && n >= 0 && n <= 8);
    }
    if (typeof resolved === 'string') {
      return resolved
        .split(/[\s,\-→;]+/)
        .map((tok) => parseInt(tok.trim(), 10))
        .filter((n) => Number.isInteger(n) && n >= 0 && n <= 8);
    }
    return [];
  }

  function parseFlexibleLabels(rawLabels, rawAltLabels) {
    const validColorKeys = new Set(TAG_COLOR_OPTIONS.map((c) => c.key));
    function convert(raw) {
      const resolved = parseFlexibleJsonValue(raw);
      if (resolved == null) return [];
      const arr = Array.isArray(resolved) ? resolved : typeof resolved === 'object' ? [resolved] : [];
      return arr
        .map((item) => {
          if (typeof item === 'string') {
            const clean = item.trim();
            return clean ? { name: clean, colorOption: 'BLUE' } : null;
          }
          if (item && typeof item === 'object') {
            const name = String(item.name != null ? item.name : item.nombre != null ? item.nombre : item.label || '').trim();
            if (!name) return null;
            const rawColor = String(item.colorOption || item.color_option || item.color || 'BLUE').trim();
            return { name, colorOption: validColorKeys.has(rawColor) ? rawColor : 'BLUE' };
          }
          return null;
        })
        .filter(Boolean);
    }
    const primary = convert(rawLabels);
    return primary.length > 0 ? primary : convert(rawAltLabels);
  }

  function parseFlexibleReceptionCheck(rawCheck, rawAltCheck) {
    function convert(raw) {
      const resolved = parseFlexibleJsonValue(raw);
      if (resolved == null) return null;
      const out = {};
      if (Array.isArray(resolved)) {
        resolved.forEach((item) => {
          if (item && typeof item === 'object') {
            const k = String(item.key || item.item || item.id || item.name || '').trim();
            const v = String(item.status || item.state || item.value || item.estado || '').trim();
            if (k && CHECK_STATES.includes(v)) out[k] = v;
          }
        });
        return Object.keys(out).length > 0 ? out : null;
      }
      if (typeof resolved === 'object') {
        Object.keys(resolved).forEach((k) => {
          const v = String(resolved[k] || '').trim();
          if (CHECK_STATES.includes(v)) out[k] = v;
        });
        return Object.keys(out).length > 0 ? out : null;
      }
      return null;
    }
    const primary = convert(rawCheck);
    const fallback = primary || convert(rawAltCheck);
    const check = defaultReceptionCheck();
    if (fallback) {
      Object.keys(fallback).forEach((k) => {
        if (k in check) check[k] = fallback[k];
      });
    }
    return check;
  }

  function buildSupplierSearchUrl(template, query) {
    const q = encodeURIComponent(String(query || '').trim());
    return String(template || '').replace(/\{QUERY\}/gi, q);
  }

  function syncSlug(str) {
    return String(str || '')
      .trim()
      .toLowerCase()
      .replace(/\s+/g, ' ');
  }

  function orderSyncId(tallerId, orderCode) {
    return `${String(tallerId || DEFAULT_TALLER_ID).trim()}__${String(orderCode || '').trim().toUpperCase()}`;
  }

  function sparePartSyncKey(name, compatibleModel) {
    return `${syncSlug(name)}|${syncSlug(compatibleModel)}`;
  }

  function sparePartSyncId(tallerId, name, compatibleModel) {
    return `${String(tallerId || DEFAULT_TALLER_ID).trim()}__${syncSlug(name)}__${syncSlug(compatibleModel)}`;
  }

  function cashMovementSyncKey(type, timestampMillis, amount, description) {
    const cents = Math.round((Number(amount) || 0) * 100);
    return `${String(type || 'INGRESO_EXTRA').trim()}|${Number(timestampMillis) || 0}|${cents}|${syncSlug(description)}`;
  }

  function cashMovementSyncId(tallerId, type, timestampMillis, amount, description) {
    const cents = Math.round((Number(amount) || 0) * 100);
    return `${String(tallerId || DEFAULT_TALLER_ID).trim()}__${String(type || 'INGRESO_EXTRA').trim()}__${Number(timestampMillis) || 0}__${cents}__${syncSlug(description)}`;
  }

  function tarifarioSyncKey(name, category) {
    return `${syncSlug(name)}|${syncSlug(category)}`;
  }

  function tarifarioSyncId(tallerId, name, category) {
    return `${String(tallerId || DEFAULT_TALLER_ID).trim()}__${syncSlug(name)}__${syncSlug(category)}`;
  }

  function applyTarifarioPercentage(price, percent, roundToHundreds) {
    const safeBase = Math.max(0, Number(price) || 0);
    const pct = Number(percent) || 0;
    const raw = Math.max(0, safeBase * (1 + pct / 100));
    if (roundToHundreds) {
      return Math.round(raw / 100) * 100;
    }
    return Math.round(raw * 100) / 100;
  }

  function applyBulkTarifarioPercentage(items, percent, roundToHundreds, nowMillis) {
    const now = nowMillis != null ? Number(nowMillis) : Date.now();
    return (Array.isArray(items) ? items : []).map((item) => ({
      ...item,
      price: applyTarifarioPercentage(item.price, percent, roundToHundreds),
      updatedAtMillis: now
    }));
  }

  function tarifarioToRemoteDto(item, tallerId, eliminado, overrideUpdatedAt, userId) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const name = String(item.name || '').trim();
    const category = String(item.category || 'General').trim() || 'General';
    const dto = {
      id: tarifarioSyncId(cleanTaller, name, category),
      taller_id: cleanTaller,
      nombre: name,
      categoria: category,
      precio: Math.max(0, Number(item.price) || 0),
      updated_at_millis: overrideUpdatedAt != null ? Number(overrideUpdatedAt) : Number(item.updatedAtMillis) || Date.now(),
      eliminado: Boolean(eliminado)
    };
    const cleanUid = String(userId || '').trim();
    if (cleanUid) dto.user_id = cleanUid;
    return dto;
  }

  function remoteDtoToTarifarioItem(dto, existingLocalId) {
    return {
      id: existingLocalId || Date.now() + Math.floor(Math.random() * 10000),
      name: String(dto.nombre != null ? dto.nombre : dto.name || '').trim(),
      category: String(dto.categoria != null ? dto.categoria : dto.category || 'General').trim() || 'General',
      price: Math.max(0, Number(dto.precio != null ? dto.precio : dto.price) || 0),
      updatedAtMillis: Number(dto.updated_at_millis != null ? dto.updated_at_millis : dto.updatedAtMillis) || Date.now()
    };
  }

  function orderToRemoteDto(order, tallerId, eliminado, overrideUpdatedAt, userId) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const cleanCode = String(order.orderCode || '').trim().toUpperCase();
    const check = defaultReceptionCheck();
    if (order.receptionCheck && typeof order.receptionCheck === 'object') {
      CHECK_ITEMS.forEach((item) => {
        const v = order.receptionCheck[item.key];
        if (CHECK_STATES.includes(v)) check[item.key] = v;
      });
    }
    const dto = {
      id: orderSyncId(cleanTaller, cleanCode),
      taller_id: cleanTaller,
      order_code: cleanCode,
      created_at_millis: Number(order.createdAtMillis) || Date.now(),
      updated_at_millis: overrideUpdatedAt != null ? Number(overrideUpdatedAt) : Number(order.updatedAtMillis) || Number(order.createdAtMillis) || Date.now(),
      delivered_at_millis: order.deliveredAtMillis != null ? Number(order.deliveredAtMillis) : null,
      client_name: String(order.clientName || ''),
      client_phone: String(order.clientPhone || ''),
      device_model: String(order.deviceModel || ''),
      reported_issue: String(order.reportedIssue || ''),
      estimated_delivery_millis: Number(order.estimatedDeliveryMillis) || Date.now(),
      estimated_budget: Math.max(0, Number(order.estimatedBudget) || 0),
      internal_part_cost: Math.max(0, Number(order.internalPartCost) || 0),
      status: String(order.status || 'RECIBIDO'),
      repair_notes: String(order.repairNotes || ''),
      unlock_pin: String(order.unlockPinOrPassword || ''),
      unlock_pattern: Array.isArray(order.unlockPattern) ? order.unlockPattern.filter((n) => Number.isInteger(n) && n >= 0 && n <= 8) : [],
      reception_check: check,
      used_spare_part_name: String(order.usedSparePartName || ''),
      labels: Array.isArray(order.labels)
        ? order.labels.map((l) => ({ name: String(l.name || ''), colorOption: String(l.colorOption || 'BLUE') }))
        : [],
      payment_status: String(order.paymentStatus || 'PENDIENTE'),
      advance_payment_amount: Math.max(0, Number(order.advancePaymentAmount) || 0),
      firma_base64: stripSignatureDataUrlPrefix(order.clientSignatureBase64 || ''),
      eliminado: Boolean(eliminado)
    };
    const cleanUid = String(userId || '').trim();
    if (cleanUid) dto.user_id = cleanUid;
    return dto;
  }

  function remoteDtoToOrder(dto, existingLocalId) {
    const validStatusKeys = new Set(ORDER_STATUSES.map((s) => s.key));
    const validPayKeys = new Set(PAYMENT_STATUSES.map((p) => p.key));
    const validColorKeys = new Set(TAG_COLOR_OPTIONS.map((c) => c.key));
    const now = Date.now();
    const rawCode = dto.order_code || dto.orderCode || String(dto.id || '').split('__')[1] || '';
    const code = String(rawCode).trim().toUpperCase();
    const statusRaw = String(dto.status || 'RECIBIDO').trim();
    const status = validStatusKeys.has(statusRaw) ? statusRaw : 'RECIBIDO';
    const updatedAt = Number(dto.updated_at_millis != null ? dto.updated_at_millis : dto.updatedAtMillis) || now;
    const createdAt = Number(dto.created_at_millis != null ? dto.created_at_millis : dto.createdAtMillis) || updatedAt;
    const rawDeliv = dto.delivered_at_millis !== undefined ? dto.delivered_at_millis : dto.deliveredAtMillis;
    const deliveredAt = rawDeliv != null ? Number(rawDeliv) : status === 'ENTREGADO' ? updatedAt : null;

    const check = parseFlexibleReceptionCheck(
      dto.reception_check !== undefined ? dto.reception_check : dto.receptionCheck,
      dto.checklist_json
    );
    const labels = parseFlexibleLabels(dto.labels, dto.etiquetas_json);
    const unlockPattern = parseFlexiblePattern(
      dto.unlock_pattern !== undefined ? dto.unlock_pattern : dto.unlockPattern
    );
    const payRaw = String(dto.payment_status || dto.paymentStatus || 'PENDIENTE').trim();

    return {
      id: existingLocalId || now + Math.floor(Math.random() * 10000),
      orderCode: code,
      createdAtMillis: createdAt,
      clientName: String(dto.client_name != null ? dto.client_name : dto.clientName || ''),
      clientPhone: String(dto.client_phone != null ? dto.client_phone : dto.clientPhone || ''),
      deviceModel: String(dto.device_model != null ? dto.device_model : dto.deviceModel || ''),
      reportedIssue: String(dto.reported_issue != null ? dto.reported_issue : dto.reportedIssue || ''),
      estimatedDeliveryMillis:
        Number(dto.estimated_delivery_millis != null ? dto.estimated_delivery_millis : dto.estimatedDeliveryMillis) ||
        createdAt + 86400000,
      estimatedBudget: Math.max(0, Number(dto.estimated_budget != null ? dto.estimated_budget : dto.estimatedBudget) || 0),
      internalPartCost: Math.max(0, Number(dto.internal_part_cost != null ? dto.internal_part_cost : dto.internalPartCost) || 0),
      receptionCheck: check,
      status,
      repairNotes: String(dto.repair_notes != null ? dto.repair_notes : dto.repairNotes || ''),
      updatedAtMillis: updatedAt,
      unlockPinOrPassword: String(dto.unlock_pin != null ? dto.unlock_pin : dto.unlockPin || ''),
      unlockPattern,
      photoPaths: [],
      usedSparePartId: null,
      usedSparePartName: String(dto.used_spare_part_name != null ? dto.used_spare_part_name : dto.usedSparePartName || ''),
      deliveredAtMillis: deliveredAt,
      labels,
      paymentStatus: validPayKeys.has(payRaw) ? payRaw : 'PENDIENTE',
      advancePaymentAmount: Math.max(
        0,
        Number(dto.advance_payment_amount != null ? dto.advance_payment_amount : dto.advancePaymentAmount) || 0
      ),
      clientSignatureBase64: stripSignatureDataUrlPrefix(
        dto.firma_base64 != null ? dto.firma_base64 : dto.clientSignatureBase64 || ''
      )
    };
  }

  function sparePartToRemoteDto(part, tallerId, eliminado, overrideUpdatedAt, userId) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const name = String(part.name || '').trim();
    const compatibleModel = String(part.compatibleModel || '').trim();
    const dto = {
      id: sparePartSyncId(cleanTaller, name, compatibleModel),
      taller_id: cleanTaller,
      nombre: name,
      modelo_compatible: compatibleModel,
      stock: Math.max(0, parseInt(part.stockQuantity, 10) || 0),
      costo_unitario: Math.max(0, Number(part.unitCost) || 0),
      updated_at_millis: overrideUpdatedAt != null ? Number(overrideUpdatedAt) : Number(part.updatedAtMillis) || Date.now(),
      eliminado: Boolean(eliminado)
    };
    const cleanUid = String(userId || '').trim();
    if (cleanUid) dto.user_id = cleanUid;
    return dto;
  }

  function remoteDtoToSparePart(dto, existingLocalId) {
    return {
      id: existingLocalId || Date.now() + Math.floor(Math.random() * 10000),
      name: String(dto.nombre != null ? dto.nombre : dto.name || '').trim(),
      compatibleModel: String(dto.modelo_compatible != null ? dto.modelo_compatible : dto.compatibleModel || '').trim(),
      stockQuantity: Math.max(0, parseInt(dto.stock != null ? dto.stock : dto.stockQuantity, 10) || 0),
      unitCost: Math.max(0, Number(dto.costo_unitario != null ? dto.costo_unitario : dto.unitCost) || 0),
      updatedAtMillis: Number(dto.updated_at_millis != null ? dto.updated_at_millis : dto.updatedAtMillis) || Date.now()
    };
  }

  function cashMovementToRemoteDto(mov, tallerId, eliminado, overrideUpdatedAt, userId) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const ts = Number(mov.timestampMillis) || Date.now();
    const amt = Math.max(0, Number(mov.amount) || 0);
    const dto = {
      id: cashMovementSyncId(cleanTaller, mov.type, ts, amt, mov.description),
      taller_id: cleanTaller,
      tipo: mov.type === 'EGRESO_GASTO' ? 'EGRESO_GASTO' : 'INGRESO_EXTRA',
      categoria: String(mov.category || 'General').trim(),
      descripcion: String(mov.description || '').trim(),
      monto: amt,
      timestamp_millis: ts,
      updated_at_millis: overrideUpdatedAt != null ? Number(overrideUpdatedAt) : ts,
      eliminado: Boolean(eliminado)
    };
    const cleanUid = String(userId || '').trim();
    if (cleanUid) dto.user_id = cleanUid;
    return dto;
  }

  function remoteDtoToCashMovement(dto, existingLocalId) {
    const tipo = String(dto.tipo || dto.type || 'INGRESO_EXTRA').trim();
    return {
      id: existingLocalId || Date.now() + Math.floor(Math.random() * 10000),
      type: tipo === 'EGRESO_GASTO' ? 'EGRESO_GASTO' : 'INGRESO_EXTRA',
      category: String(dto.categoria != null ? dto.categoria : dto.category || 'General').trim() || 'General',
      description: String(dto.descripcion != null ? dto.descripcion : dto.description || '').trim(),
      amount: Math.max(0, Number(dto.monto != null ? dto.monto : dto.amount) || 0),
      timestampMillis: Number(dto.timestamp_millis != null ? dto.timestamp_millis : dto.timestampMillis) || Date.now()
    };
  }

  function buildSupabaseUpsertRequest(config, table, rows) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/${table}`,
      options: {
        method: 'POST',
        headers: {
          Prefer: 'resolution=merge-duplicates',
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(rows || [])
      }
    };
  }

  function buildSupabaseFetchRequest(config, table, userId) {
    const cfg = normalizeCloudConfig(config);
    const cleanUid = String(userId || '').trim();
    const filterQuery = cleanUid
      ? `or=(user_id.eq.${encodeURIComponent(cleanUid)},taller_id.eq.${encodeURIComponent(cfg.tallerId)})`
      : `taller_id=eq.${encodeURIComponent(cfg.tallerId)}`;
    return {
      url: `${cfg.supabaseUrl}/rest/v1/${table}?${filterQuery}&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function buildSupabasePublicOrderFetchRequest(config, orderCode) {
    const cfg = normalizeCloudConfig(config);
    const cleanCode = String(orderCode || '').trim().toUpperCase();
    return {
      url: `${cfg.supabaseUrl}/rest/v1/ordenes?order_code=eq.${encodeURIComponent(cleanCode)}&eliminado=eq.false&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function buildSupabaseAuthRequest(config, mode, email, password) {
    const cfg = normalizeCloudConfig(config);
    const endpoint = mode === 'signup' ? '/auth/v1/signup' : '/auth/v1/token?grant_type=password';
    return {
      url: `${cfg.supabaseUrl}${endpoint}`,
      options: {
        method: 'POST',
        headers: {
          apikey: cfg.supabaseAnonKey,
          'Content-Type': 'application/json',
          Accept: 'application/json'
        },
        body: JSON.stringify({
          email: String(email || '').trim(),
          password: String(password || '')
        })
      }
    };
  }

  function buildSupabaseLicenseFetchRequest(config, codigo) {
    const cfg = normalizeCloudConfig(config);
    const cleanCode = String(codigo || '').trim().toUpperCase();
    return {
      url: `${cfg.supabaseUrl}/rest/v1/licencias?codigo=eq.${encodeURIComponent(cleanCode)}&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function buildSupabaseUserLicensesFetchRequest(config, userId) {
    const cfg = normalizeCloudConfig(config);
    const cleanUid = String(userId || '').trim();
    return {
      url: `${cfg.supabaseUrl}/rest/v1/licencias?user_id=eq.${encodeURIComponent(cleanUid)}&activa=eq.true&select=*`,
      options: {
        method: 'GET',
        headers: {
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          Accept: 'application/json'
        }
      }
    };
  }

  function buildSupabaseLicenseClaimRequest(config, codigo, userId, deviceId) {
    const cfg = normalizeCloudConfig(config);
    const cleanCode = String(codigo || '').trim().toUpperCase();
    const payload = { user_id: String(userId || '').trim() };
    const cleanDevice = String(deviceId || '').trim();
    if (cleanDevice) {
      payload.device_id = cleanDevice;
    }
    return {
      url: `${cfg.supabaseUrl}/rest/v1/licencias?codigo=eq.${encodeURIComponent(cleanCode)}`,
      options: {
        method: 'PATCH',
        headers: {
          Prefer: 'return=representation',
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          'Content-Type': 'application/json',
          Accept: 'application/json'
        },
        body: JSON.stringify(payload)
      }
    };
  }

  function generateRandomVipCode(tipo) {
    const normType = String(tipo || 'MENSUAL').trim().toUpperCase();
    const isLifetime = normType === 'VITALICIA' || normType === 'DE_POR_VIDA' || normType === 'LIFETIME';
    const prefix = isLifetime ? 'TF-VIP-' : 'TF-MES-';
    const num = Math.floor(10000 + Math.random() * 90000);
    return `${prefix}${num}`;
  }

  function computeMonthlyLicenseIsoExpiry(nowMillis) {
    const base = Number.isFinite(Number(nowMillis)) ? Number(nowMillis) : Date.now();
    return new Date(base + 30 * 86400000).toISOString();
  }

  function buildSupabaseLicenseCreatePayload(tipo, nowMillis, codeOverride) {
    const normRaw = String(tipo || 'MENSUAL').trim().toUpperCase();
    const isLifetime = normRaw === 'VITALICIA' || normRaw === 'DE_POR_VIDA' || normRaw === 'LIFETIME';
    const canonicalType = isLifetime ? 'VITALICIA' : 'MENSUAL';
    const codigo = codeOverride
      ? String(codeOverride).trim().toUpperCase()
      : generateRandomVipCode(canonicalType);
    return {
      codigo,
      tipo: canonicalType,
      activa: true,
      fecha_vencimiento: isLifetime ? null : computeMonthlyLicenseIsoExpiry(nowMillis)
    };
  }

  function buildSupabaseLicenseCreateRequest(config, payload) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/licencias`,
      options: {
        method: 'POST',
        headers: {
          Prefer: 'return=representation',
          apikey: cfg.supabaseAnonKey,
          Authorization: `Bearer ${cfg.supabaseAnonKey}`,
          'Content-Type': 'application/json',
          Accept: 'application/json'
        },
        body: JSON.stringify(payload)
      }
    };
  }

  function buildShareVipCodeMessage(codigo, tipo, fechaVencimientoIso) {
    const cleanCode = String(codigo || '').trim().toUpperCase();
    const isLifetime = String(tipo || '').trim().toUpperCase() === 'VITALICIA';
    const planLabel = isLifetime
      ? 'Licencia De Por Vida (Vitalicia)'
      : `Licencia Mensual (30 días${fechaVencimientoIso ? `, vence el ${formatDate(parseLicenseExpiryMillis(fechaVencimientoIso))}` : ''})`;
    return [
      '¡Hola! Aquí tienes tu código de activación para *TallerFix PRO / VIP*:',
      '',
      `🔑 Código: *${cleanCode}*`,
      `📋 Plan: ${planLabel}`,
      '',
      'Para activarlo:',
      '1. Abre TallerFix e inicia sesión en *Mi Cuenta TallerFix*.',
      '2. Entra a *TallerFix PRO / VIP* y pega este código.',
      '¡Listo!'
    ].join('\n');
  }

  function buildShareVipCodeWhatsAppUrl(codigo, tipo, fechaVencimientoIso) {
    const msg = buildShareVipCodeMessage(codigo, tipo, fechaVencimientoIso);
    return `https://api.whatsapp.com/send?text=${encodeURIComponent(msg)}`;
  }

  function mergeRemoteDataIntoLocalState(localState, remoteSnapshot, tallerId) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const remoteOrders = Array.isArray(remoteSnapshot && remoteSnapshot.ordenes) ? remoteSnapshot.ordenes : [];
    const remoteParts = Array.isArray(remoteSnapshot && remoteSnapshot.repuestos) ? remoteSnapshot.repuestos : [];
    const remoteMovs = Array.isArray(remoteSnapshot && remoteSnapshot.caja_movimientos) ? remoteSnapshot.caja_movimientos : [];

    // 1. Merge Orders
    const localOrders = Array.isArray(localState && localState.orders) ? localState.orders.map((o) => ({ ...o })) : [];
    const orderMap = new Map();
    localOrders.forEach((o) => {
      const code = String(o.orderCode || '').trim().toUpperCase();
      if (code) orderMap.set(code, o);
    });
    const remoteOrdersByCode = new Map();
    remoteOrders.forEach((dto) => {
      const code = String(dto.order_code || dto.orderCode || String(dto.id || '').split('__')[1] || '')
        .trim()
        .toUpperCase();
      if (code) remoteOrdersByCode.set(code, dto);
    });

    remoteOrdersByCode.forEach((remoteDto, code) => {
      const local = orderMap.get(code);
      const remoteUpdated = Number(remoteDto.updated_at_millis != null ? remoteDto.updated_at_millis : remoteDto.updatedAtMillis) || 0;
      const isDeleted = Boolean(remoteDto.eliminado || remoteDto.deleted);
      if (isDeleted) {
        if (local && remoteUpdated >= (Number(local.updatedAtMillis) || 0)) {
          orderMap.delete(code);
        }
      } else if (!local) {
        orderMap.set(code, remoteDtoToOrder(remoteDto));
      } else if (remoteUpdated > (Number(local.updatedAtMillis) || 0)) {
        const merged = remoteDtoToOrder(remoteDto, local.id);
        merged.photoPaths = local.photoPaths || [];
        merged.usedSparePartId = local.usedSparePartId || null;
        orderMap.set(code, merged);
      }
    });

    const ordersToPushUp = [];
    localOrders.forEach((local) => {
      const code = String(local.orderCode || '').trim().toUpperCase();
      if (!code) return;
      const remote = remoteOrdersByCode.get(code);
      const remoteUpdated = remote ? Number(remote.updated_at_millis || remote.updatedAtMillis) || 0 : 0;
      const isDeleted = remote ? Boolean(remote.eliminado || remote.deleted) : false;
      if (!remote || (isDeleted && (Number(local.updatedAtMillis) || 0) > remoteUpdated) || (!isDeleted && (Number(local.updatedAtMillis) || 0) > remoteUpdated)) {
        ordersToPushUp.push(orderToRemoteDto(local, cleanTaller, false, null, localState && localState.userId));
      }
    });

    // 2. Merge Spare Parts
    const localParts = Array.isArray(localState && localState.spareParts) ? localState.spareParts.map((p) => ({ ...p })) : [];
    const partMap = new Map();
    localParts.forEach((p) => {
      const key = sparePartSyncKey(p.name, p.compatibleModel);
      if (p.name) partMap.set(key, p);
    });
    const remotePartsByKey = new Map();
    remoteParts.forEach((dto) => {
      const name = String(dto.nombre != null ? dto.nombre : dto.name || '').trim();
      const model = String(dto.modelo_compatible != null ? dto.modelo_compatible : dto.compatibleModel || '').trim();
      if (name) remotePartsByKey.set(sparePartSyncKey(name, model), dto);
    });

    remotePartsByKey.forEach((remoteDto, key) => {
      const local = partMap.get(key);
      const remoteUpdated = Number(remoteDto.updated_at_millis != null ? remoteDto.updated_at_millis : remoteDto.updatedAtMillis) || 0;
      const isDeleted = Boolean(remoteDto.eliminado || remoteDto.deleted);
      if (isDeleted) {
        if (local && remoteUpdated >= (Number(local.updatedAtMillis) || 0)) {
          partMap.delete(key);
        }
      } else if (!local) {
        partMap.set(key, remoteDtoToSparePart(remoteDto));
      } else if (remoteUpdated > (Number(local.updatedAtMillis) || 0)) {
        partMap.set(key, remoteDtoToSparePart(remoteDto, local.id));
      }
    });

    const partsToPushUp = [];
    localParts.forEach((local) => {
      if (!local.name) return;
      const key = sparePartSyncKey(local.name, local.compatibleModel);
      const remote = remotePartsByKey.get(key);
      const remoteUpdated = remote ? Number(remote.updated_at_millis || remote.updatedAtMillis) || 0 : 0;
      const isDeleted = remote ? Boolean(remote.eliminado || remote.deleted) : false;
      if (!remote || (isDeleted && (Number(local.updatedAtMillis) || 0) > remoteUpdated) || (!isDeleted && (Number(local.updatedAtMillis) || 0) > remoteUpdated)) {
        partsToPushUp.push(sparePartToRemoteDto(local, cleanTaller, false, null, localState && localState.userId));
      }
    });

    // 3. Merge Cash Movements
    const localMovs = Array.isArray(localState && localState.cashMovements) ? localState.cashMovements.map((m) => ({ ...m })) : [];
    const movMap = new Map();
    localMovs.forEach((m) => {
      movMap.set(cashMovementSyncKey(m.type, m.timestampMillis, m.amount, m.description), m);
    });
    const remoteMovsByKey = new Map();
    remoteMovs.forEach((dto) => {
      const tipo = String(dto.tipo || dto.type || 'INGRESO_EXTRA').trim();
      const ts = Number(dto.timestamp_millis != null ? dto.timestamp_millis : dto.timestampMillis) || 0;
      const amt = Number(dto.monto != null ? dto.monto : dto.amount) || 0;
      const desc = String(dto.descripcion != null ? dto.descripcion : dto.description || '').trim();
      if (desc) remoteMovsByKey.set(cashMovementSyncKey(tipo, ts, amt, desc), dto);
    });

    remoteMovsByKey.forEach((remoteDto, key) => {
      const local = movMap.get(key);
      const remoteUpdated = Number(remoteDto.updated_at_millis != null ? remoteDto.updated_at_millis : remoteDto.updatedAtMillis) || 0;
      const isDeleted = Boolean(remoteDto.eliminado || remoteDto.deleted);
      if (isDeleted) {
        if (local && remoteUpdated >= (Number(local.timestampMillis) || 0)) {
          movMap.delete(key);
        }
      } else if (!local) {
        movMap.set(key, remoteDtoToCashMovement(remoteDto));
      }
    });

    const movementsToPushUp = [];
    localMovs.forEach((local) => {
      const key = cashMovementSyncKey(local.type, local.timestampMillis, local.amount, local.description);
      const remote = remoteMovsByKey.get(key);
      const remoteUpdated = remote ? Number(remote.updated_at_millis || remote.updatedAtMillis) || 0 : 0;
      const isDeleted = remote ? Boolean(remote.eliminado || remote.deleted) : false;
      if (!remote || (isDeleted && (Number(local.timestampMillis) || 0) > remoteUpdated)) {
        movementsToPushUp.push(cashMovementToRemoteDto(local, cleanTaller, false, null, localState && localState.userId));
      }
    });

    // 4. Merge Tarifario items
    const remoteTarifario = Array.isArray(remoteSnapshot && remoteSnapshot.tarifario) ? remoteSnapshot.tarifario : [];
    const localTarifario = Array.isArray(localState && localState.tarifario) ? localState.tarifario.map((t) => ({ ...t })) : [];
    const tarifarioMap = new Map();
    localTarifario.forEach((t) => {
      const key = tarifarioSyncKey(t.name, t.category);
      if (t.name) tarifarioMap.set(key, t);
    });
    const remoteTarifarioByKey = new Map();
    remoteTarifario.forEach((dto) => {
      const name = String(dto.nombre != null ? dto.nombre : dto.name || '').trim();
      const cat = String(dto.categoria != null ? dto.categoria : dto.category || 'General').trim() || 'General';
      if (name) remoteTarifarioByKey.set(tarifarioSyncKey(name, cat), dto);
    });

    remoteTarifarioByKey.forEach((remoteDto, key) => {
      const local = tarifarioMap.get(key);
      const remoteUpdated = Number(remoteDto.updated_at_millis != null ? remoteDto.updated_at_millis : remoteDto.updatedAtMillis) || 0;
      const isDeleted = Boolean(remoteDto.eliminado || remoteDto.deleted);
      if (isDeleted) {
        if (local && remoteUpdated >= (Number(local.updatedAtMillis) || 0)) {
          tarifarioMap.delete(key);
        }
      } else if (!local) {
        tarifarioMap.set(key, remoteDtoToTarifarioItem(remoteDto));
      } else if (remoteUpdated > (Number(local.updatedAtMillis) || 0)) {
        tarifarioMap.set(key, remoteDtoToTarifarioItem(remoteDto, local.id));
      }
    });

    const tarifarioToPushUp = [];
    localTarifario.forEach((local) => {
      if (!local.name) return;
      const key = tarifarioSyncKey(local.name, local.category);
      const remote = remoteTarifarioByKey.get(key);
      const remoteUpdated = remote ? Number(remote.updated_at_millis || remote.updatedAtMillis) || 0 : 0;
      const isDeleted = remote ? Boolean(remote.eliminado || remote.deleted) : false;
      if (!remote || (isDeleted && (Number(local.updatedAtMillis) || 0) > remoteUpdated) || (!isDeleted && (Number(local.updatedAtMillis) || 0) > remoteUpdated)) {
        tarifarioToPushUp.push(tarifarioToRemoteDto(local, cleanTaller, false, null, localState && localState.userId));
      }
    });

    return {
      orders: Array.from(orderMap.values()),
      spareParts: Array.from(partMap.values()),
      cashMovements: Array.from(movMap.values()),
      tarifario: Array.from(tarifarioMap.values()),
      toPushUp: {
        ordenes: ordersToPushUp,
        repuestos: partsToPushUp,
        caja_movimientos: movementsToPushUp,
        tarifario: tarifarioToPushUp
      }
    };
  }

  // ==================== Secret Codes Directory & IMEI Validator (ENACOM) ====================
  const ENACOM_OFFICIAL_URL = 'https://www.enacom.gob.ar/imei';
  const SECRET_CODE_BRANDS = [
    { id: 'SAMSUNG', label: 'Samsung' },
    { id: 'MOTOROLA', label: 'Motorola' },
    { id: 'XIAOMI', label: 'Xiaomi / Redmi / POCO' },
    { id: 'IPHONE', label: 'iPhone / iOS' },
    { id: 'UNIVERSAL', label: 'Universal / Android' }
  ];

  const SECRET_WORKSHOP_CODES = [
    {
      id: 'sam_hw_test',
      code: '*#0*#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Test completo de hardware (LCD, Táctil y Sensores)',
      description: 'Menú oficial Samsung para probar colores RGB, táctil, altavoz, vibración, cámaras y sensores.',
      destructive: false,
      keywords: ['test hardware', 'pantalla', 'tactil', 'sensores', 'rgb', 'camara']
    },
    {
      id: 'sam_imei',
      code: '*#06#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Consultar IMEI y número de serie',
      description: 'Muestra IMEI 1, IMEI 2, MEID y S/N en pantalla para verificar en ENACOM.',
      destructive: false,
      keywords: ['imei', 'serie', 'enacom']
    },
    {
      id: 'sam_battery',
      code: '*#0228#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Estado y calibración de batería (Battery Status)',
      description: 'Muestra voltaje real en mV, nivel ADC y Quick Start para recalibrar porcentaje.',
      destructive: false,
      keywords: ['bateria', 'voltaje', 'calibrar', 'porcentaje']
    },
    {
      id: 'sam_sw_version',
      code: '*#1234#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Versión de software (AP / CP / CSC)',
      description: 'Indica versión exacta de compilación, módem y región CSC antes de flashear.',
      destructive: false,
      keywords: ['version software', 'firmware', 'csc', 'binario', 'flash']
    },
    {
      id: 'sam_sw_hw_info',
      code: '*#12580*369#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Información combinada de Software y Hardware',
      description: 'Detalla versión AP/CP/CSC y fecha de calibración RF de placa.',
      destructive: false,
      keywords: ['version software', 'hardware', 'placa']
    },
    {
      id: 'sam_sysdump',
      code: '*#9900#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'SysDump (Logs de sistema y batería)',
      description: 'Revisión de registros de fallas, liberar memoria dump y diagnóstico energético.',
      destructive: false,
      keywords: ['bateria', 'logs', 'memoria', 'ingeniero']
    },
    {
      id: 'sam_quick_test',
      code: '*#7353#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Menú rápido de test (Audio, Cámara y Bluetooth)',
      description: 'Pruebas rápidas de melodía, vibración, altavoz, cámara y proximidad.',
      destructive: false,
      keywords: ['test hardware', 'audio', 'parlante', 'vibracion']
    },
    {
      id: 'sam_usb',
      code: '*#0808#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Configuración de puerto USB (MTP / ADB)',
      description: 'Cambia el modo de conexión USB cuando la PC no detecta el dispositivo.',
      destructive: false,
      keywords: ['usb', 'adb', 'mtp', 'software']
    },
    {
      id: 'sam_hard_reset',
      code: '*2767*3855#',
      brand: 'SAMSUNG',
      brandLabel: 'Samsung',
      title: 'Hard Reset total inmediato',
      description: 'Formatea el teléfono por completo y restablece valores de fábrica sin confirmación.',
      destructive: true,
      keywords: ['reset', 'formatear', 'fabrica', 'borrar']
    },
    {
      id: 'moto_cqa',
      code: '*#*#2486#*#*',
      brand: 'MOTOROLA',
      brandLabel: 'Motorola',
      title: 'CQA Test (Test de Hardware oficial Motorola)',
      description: 'Abre Moto CQA Hardware Test para probar pantalla, táctil, carga, audio y sensores.',
      destructive: false,
      keywords: ['test hardware', 'cqa', 'tactil', 'bateria', 'audio']
    },
    {
      id: 'moto_imei',
      code: '*#06#',
      brand: 'MOTOROLA',
      brandLabel: 'Motorola',
      title: 'Ver IMEI 1, IMEI 2 y número de serie',
      description: 'Despliega los códigos IMEI para validar en ENACOM o cargar en la orden.',
      destructive: false,
      keywords: ['imei', 'serie', 'enacom']
    },
    {
      id: 'moto_info',
      code: '*#*#4636#*#*',
      brand: 'MOTOROLA',
      brandLabel: 'Motorola',
      title: 'Información de teléfono, red, Wi-Fi y batería',
      description: 'Verifica salud/voltaje de batería, señal móvil y estadísticas de uso.',
      destructive: false,
      keywords: ['bateria', 'senal', 'red', 'wifi', 'menu ingeniero']
    },
    {
      id: 'moto_regulatory',
      code: '*#07#',
      brand: 'MOTOROLA',
      brandLabel: 'Motorola',
      title: 'Etiqueta regulatoria y modelo XT exacto',
      description: 'Confirma modelo técnico XT exacto y certificaciones del equipo.',
      destructive: false,
      keywords: ['modelo', 'version software']
    },
    {
      id: 'moto_factory_reset',
      code: '*#*#7780#*#*',
      brand: 'MOTOROLA',
      brandLabel: 'Motorola',
      title: 'Restablecer valores de fábrica',
      description: 'Borra aplicaciones, cuentas y configuración personal del teléfono.',
      destructive: true,
      keywords: ['reset', 'fabrica', 'borrar', 'formatear']
    },
    {
      id: 'xiaomi_cit',
      code: '*#*#64663#*#*',
      brand: 'XIAOMI',
      brandLabel: 'Xiaomi / Redmi / POCO',
      title: 'CIT Test (Menú completo de Test de Hardware)',
      description: 'Diagnóstico integral MIUI / HyperOS para táctil, sensores, parlantes, cámaras y SIM.',
      destructive: false,
      keywords: ['test hardware', 'cit', 'miui', 'hyperos', 'tactil']
    },
    {
      id: 'xiaomi_cit_alt',
      code: '*#*#6484#*#*',
      brand: 'XIAOMI',
      brandLabel: 'Xiaomi / Redmi / POCO',
      title: 'CIT Alternativo (Pruebas de fábrica)',
      description: 'Acceso alternativo al test de hardware Xiaomi cuando 64663 no abre.',
      destructive: false,
      keywords: ['test hardware', 'cit', 'menu ingeniero']
    },
    {
      id: 'xiaomi_battery',
      code: '*#*#6485#*#*',
      brand: 'XIAOMI',
      brandLabel: 'Xiaomi / Redmi / POCO',
      title: 'Diagnóstico avanzado de batería y ciclos',
      description: 'Muestra salud MB_06, ciclos de carga reales MF_02, voltaje y temperatura.',
      destructive: false,
      keywords: ['bateria', 'ciclos', 'salud', 'voltaje']
    },
    {
      id: 'xiaomi_imei',
      code: '*#06#',
      brand: 'XIAOMI',
      brandLabel: 'Xiaomi / Redmi / POCO',
      title: 'Consultar IMEI / EID',
      description: 'Muestra IMEI 1, IMEI 2 y códigos identificadores del equipo.',
      destructive: false,
      keywords: ['imei', 'enacom']
    },
    {
      id: 'xiaomi_ram_sw',
      code: '*#*#3264#*#*',
      brand: 'XIAOMI',
      brandLabel: 'Xiaomi / Redmi / POCO',
      title: 'Versión de memoria RAM y software',
      description: 'Muestra datos de memoria RAM y revisión de software instalada.',
      destructive: false,
      keywords: ['version software', 'ram', 'memoria']
    },
    {
      id: 'ios_imei',
      code: '*#06#',
      brand: 'IPHONE',
      brandLabel: 'iPhone / iOS',
      title: 'Ver IMEI, IMEI2, MEID y EID (eSIM)',
      description: 'Muestra al instante el IMEI físico/eSIM y número de serie sin entrar a Ajustes.',
      destructive: false,
      keywords: ['imei', 'esim', 'enacom']
    },
    {
      id: 'ios_field_test',
      code: '*3001#12345#*',
      brand: 'IPHONE',
      brandLabel: 'iPhone / iOS',
      title: 'Field Test Mode (Menú ingeniero de señal iOS)',
      description: 'Muestra señal en dBm, bandas LTE/5G activas y estado de radio/baseband.',
      destructive: false,
      keywords: ['menu ingeniero', 'senal', 'baseband', 'lte', '5g']
    },
    {
      id: 'ios_call_forward',
      code: '*#21#',
      brand: 'IPHONE',
      brandLabel: 'iPhone / iOS',
      title: 'Estado de desvío de llamadas',
      description: 'Verifica en la línea si hay desvíos de voz o datos activados.',
      destructive: false,
      keywords: ['llamadas', 'desvio', 'senal']
    },
    {
      id: 'uni_imei',
      code: '*#06#',
      brand: 'UNIVERSAL',
      brandLabel: 'Universal / Android',
      title: 'Consultar IMEI (Universal)',
      description: 'Compatible con casi todos los celulares Android e iOS para ver el IMEI.',
      destructive: false,
      keywords: ['imei', 'enacom', 'serie']
    },
    {
      id: 'uni_testing',
      code: '*#*#4636#*#*',
      brand: 'UNIVERSAL',
      brandLabel: 'Universal / Android',
      title: 'Menú de pruebas Android (Teléfono, Batería y Wi-Fi)',
      description: 'Muestra estadísticas de señal, tipo de red, salud de batería y pruebas Wi-Fi.',
      destructive: false,
      keywords: ['bateria', 'menu ingeniero', 'wifi', 'senal', 'test hardware']
    },
    {
      id: 'uni_mtk',
      code: '*#*#3646633#*#*',
      brand: 'UNIVERSAL',
      brandLabel: 'Universal / Android',
      title: 'Menú Ingeniero MediaTek (MTK Engineering Mode)',
      description: 'Acceso técnico en equipos MediaTek para testear bandas RF, audio, sensores y GPS.',
      destructive: false,
      keywords: ['menu ingeniero', 'mediatek', 'mtk', 'test hardware', 'audio']
    },
    {
      id: 'uni_sw_ver',
      code: '*#0000#',
      brand: 'UNIVERSAL',
      brandLabel: 'Universal / Android',
      title: 'Versión de software y compilación',
      description: 'Muestra versión de firmware y modelo en Huawei, Honor y equipos genéricos.',
      destructive: false,
      keywords: ['version software', 'firmware', 'compilacion']
    },
    {
      id: 'uni_touch',
      code: '*#*#2664#*#*',
      brand: 'UNIVERSAL',
      brandLabel: 'Universal / Android',
      title: 'Test de pantalla táctil',
      description: 'Prueba la respuesta del panel táctil en equipos Android compatibles.',
      destructive: false,
      keywords: ['test hardware', 'tactil', 'pantalla']
    },
    {
      id: 'uni_reset',
      code: '*#*#7780#*#*',
      brand: 'UNIVERSAL',
      brandLabel: 'Universal / Android',
      title: 'Restablecer datos de fábrica Android',
      description: 'Inicia el borrado de datos del usuario, cuentas y aplicaciones instaladas.',
      destructive: true,
      keywords: ['reset', 'fabrica', 'borrar', 'formatear']
    }
  ];

  function normalizeSearchText(str) {
    return String(str || '')
      .toLowerCase()
      .replace(/[áàäâ]/g, 'a')
      .replace(/[éèëê]/g, 'e')
      .replace(/[íìïî]/g, 'i')
      .replace(/[óòöô]/g, 'o')
      .replace(/[úùüû]/g, 'u')
      .replace(/ñ/g, 'n')
      .trim();
  }

  function filterSecretCodes(query, brandFilter) {
    const cleanBrand = brandFilter && brandFilter !== 'ALL' ? String(brandFilter).trim().toUpperCase() : null;
    const tokens = normalizeSearchText(query).split(/\s+/).filter(Boolean);
    return SECRET_WORKSHOP_CODES.filter((item) => {
      if (cleanBrand && item.brand !== cleanBrand) return false;
      if (!tokens.length) return true;
      const haystack = normalizeSearchText(
        `${item.brandLabel} ${item.code} ${item.title} ${item.description} ${(item.keywords || []).join(' ')}`
      );
      return tokens.every((t) => haystack.includes(t));
    });
  }

  function sanitizeImeiDigits(raw) {
    return String(raw || '').replace(/\D+/g, '');
  }

  function computeImeiLuhnCheckDigit(firstFourteen) {
    const clean = sanitizeImeiDigits(firstFourteen);
    if (clean.length < 14) return null;
    let sum = 0;
    for (let i = 0; i < 14; i++) {
      let d = Number(clean[i]);
      if (i % 2 === 1) {
        d *= 2;
        if (d > 9) d -= 9;
      }
      sum += d;
    }
    return (10 - (sum % 10)) % 10;
  }

  function validateImeiLuhn(rawInput) {
    const digits = sanitizeImeiDigits(rawInput);
    if (!digits) {
      return {
        sanitizedDigits: '',
        status: 'EMPTY',
        isValid: false,
        expectedCheckDigit: null,
        tacPrefix: '',
        message: 'Ingresa o pega un IMEI de 15 dígitos para validar el dígito verificador.'
      };
    }
    if (digits.length < 15) {
      return {
        sanitizedDigits: digits,
        status: 'INCOMPLETE',
        isValid: false,
        expectedCheckDigit: null,
        tacPrefix: digits.length >= 8 ? digits.slice(0, 8) : '',
        message: `Faltan ${15 - digits.length} dígitos (${digits.length}/15).`
      };
    }
    if (digits.length > 15) {
      return {
        sanitizedDigits: digits,
        status: 'TOO_LONG',
        isValid: false,
        expectedCheckDigit: null,
        tacPrefix: digits.slice(0, 8),
        message: `El IMEI debe tener exactamente 15 dígitos (ingresaste ${digits.length}).`
      };
    }
    const expected = computeImeiLuhnCheckDigit(digits.slice(0, 14));
    const actual = Number(digits[14]);
    const tacPrefix = digits.slice(0, 8);
    if (expected !== null && actual === expected) {
      return {
        sanitizedDigits: digits,
        status: 'VALID',
        isValid: true,
        expectedCheckDigit: expected,
        tacPrefix,
        message: `IMEI válido (Luhn correcto · TAC ${tacPrefix}). Listo para consultar en ENACOM.`
      };
    }
    return {
      sanitizedDigits: digits,
      status: 'INVALID_CHECKSUM',
      isValid: false,
      expectedCheckDigit: expected,
      tacPrefix,
      message: `IMEI inválido según algoritmo de Luhn (termina en ${actual}, debería terminar en ${expected != null ? expected : '?'}).`
    };
  }

  function extractImeisFromText(text) {
    const matches = String(text || '').match(/(?<!\d)\d{15}(?!\d)/g);
    if (!matches) return [];
    return Array.from(new Set(matches));
  }

  // ==================== Identificador de Modelo (Código Técnico + Foto Gemini IA) ====================
  const MODEL_TECH_BRANDS = [
    { id: 'SAMSUNG', label: 'Samsung' },
    { id: 'MOTOROLA', label: 'Motorola' },
    { id: 'XIAOMI', label: 'Xiaomi / Redmi / POCO' },
    { id: 'IPHONE', label: 'iPhone' }
  ];

  const MODEL_TECH_CATALOG = [
    // Samsung
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A035M', commercialName: 'Samsung Galaxy A03 (4G)', variantNote: 'Módulo distinto al A03s (SM-A037M) y A03 Core (SM-A032M)', keywords: 'a03 a035 sm-a035m', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en isla vertical', cameraCountLabel: '2 cámaras', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.5"', connectorType: 'Micro-USB', networkVariants: 'Solo 4G (A035M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A037M', commercialName: 'Samsung Galaxy A03s', variantNote: 'Lector de huella lateral y USB-C; distinto al A03 normal', keywords: 'a03s a037 sm-a037m', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A037M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A042M', commercialName: 'Samsung Galaxy A04e', variantNote: '2 cámaras traseras sin huella; verificar flex de módulo', keywords: 'a04e a042 sm-a042m', cameraLayout: 'DUAL_VERTICAL_LOOSE', cameraLayoutLabel: '2 lentes sueltos verticales', cameraCountLabel: '2 cámaras', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A042M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A045M', commercialName: 'Samsung Galaxy A04 (4G)', variantNote: 'Distinto flex y cámara al A04s (SM-A047M) y A04e', keywords: 'a04 a045 sm-a045m', cameraLayout: 'DUAL_VERTICAL_LOOSE', cameraLayoutLabel: '2 lentes sueltos verticales', cameraCountLabel: '2 cámaras', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A045M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A047M', commercialName: 'Samsung Galaxy A04s', variantNote: 'Triple cámara trasera sin isla + huella lateral', keywords: 'a04s a047 sm-a047m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A047M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A055M', commercialName: 'Samsung Galaxy A05 (4G)', variantNote: 'Módulo 6.7" sin huella lateral; distinto al A05s', keywords: 'a05 a055 sm-a055m', cameraLayout: 'DUAL_VERTICAL_LOOSE', cameraLayoutLabel: '2 lentes sueltos verticales', cameraCountLabel: '2 cámaras', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.7"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A055M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A057M', commercialName: 'Samsung Galaxy A05s', variantNote: 'FHD+ 90Hz con huella lateral y triple cámara suelta', keywords: 'a05s a057 sm-a057m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras', fingerprintLocation: 'Lateral (botón)', screenInches: '6.7"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A057M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A125M', commercialName: 'Samsung Galaxy A12 (MediaTek)', variantNote: 'Verificar versión de flex antes de pedir módulo (A125 vs A127)', keywords: 'a12 a125 sm-a125m', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras (2×2)', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '4G (A125 / A127)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A127M', commercialName: 'Samsung Galaxy A12 Nacho (Exynos)', variantNote: 'Placa Exynos; módulo compatible verificando revisión', keywords: 'a12 nacho a127 sm-a127m', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras (2×2)', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '4G Exynos (A127M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A135M', commercialName: 'Samsung Galaxy A13 (4G)', variantNote: '4G: 4 cámaras traseras; módulo distinto al A13 5G (SM-A136M)', keywords: 'a13 4g a135 sm-a135m', cameraLayout: 'QUAD_SAMSUNG_LOOSE', cameraLayoutLabel: '4 aros sueltos sin isla', cameraCountLabel: '4 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '4G (incomp. con 5G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A136M', commercialName: 'Samsung Galaxy A13 (5G)', variantNote: '5G: 3 cámaras traseras; repuestos distintos al A13 4G', keywords: 'a13 5g a136 sm-a136m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G (incomp. con 4G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A145M', commercialName: 'Samsung Galaxy A14 (4G)', variantNote: '4G: distinto flex de carga y módulo respecto al A14 5G (SM-A146M)', keywords: 'a14 4g a145 sm-a145m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '4G (incomp. con 5G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A146M', commercialName: 'Samsung Galaxy A14 (5G)', variantNote: '5G: verificar versión de placa y módulo distinto al 4G', keywords: 'a14 5g a146 sm-a146m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '5G (incomp. con 4G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A155M', commercialName: 'Samsung Galaxy A15 (4G)', variantNote: '4G: pantalla Super AMOLED 90Hz; verificar marco 4G vs 5G', keywords: 'a15 4g a155 sm-a155m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '4G (Key Island)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A156M', commercialName: 'Samsung Galaxy A15 (5G)', variantNote: '5G: placa y sub-placa distintas al A15 4G', keywords: 'a15 5g a156 sm-a156m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G (Key Island)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A225M', commercialName: 'Samsung Galaxy A22 (4G)', variantNote: '4G: pantalla AMOLED 6.4" (incompatible con A22 5G LCD)', keywords: 'a22 4g a225 sm-a225m', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras (2×2)', fingerprintLocation: 'Lateral (botón)', screenInches: '6.4"', connectorType: 'USB-C', networkVariants: '4G AMOLED (no 5G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A226B', commercialName: 'Samsung Galaxy A22 (5G)', variantNote: '5G: pantalla LCD IPS 6.6" (incompatible con A22 4G)', keywords: 'a22 5g a226 sm-a226b', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (3+flash)', cameraCountLabel: '3 cámaras + flash', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '5G LCD (no 4G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A235M', commercialName: 'Samsung Galaxy A23 (4G)', variantNote: '4G: verificar pin de carga y módulo distinto al A23 5G', keywords: 'a23 4g a235 sm-a235m', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '4G (incomp. con 5G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A236M', commercialName: 'Samsung Galaxy A23 (5G)', variantNote: '5G: distinto flex principal respecto al A23 4G', keywords: 'a23 5g a236 sm-a236m', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '5G (incomp. con 4G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A245M', commercialName: 'Samsung Galaxy A24 (4G)', variantNote: 'Super AMOLED 6.5"; cámara triple vertical suelta', keywords: 'a24 4g a245 sm-a245m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (A245M)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A256E', commercialName: 'Samsung Galaxy A25 (5G)', variantNote: 'Super AMOLED 120Hz con diseño Key Island', keywords: 'a25 5g a256 sm-a256e', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G (A256E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A325M', commercialName: 'Samsung Galaxy A32 (4G)', variantNote: '4G: AMOLED 6.4" con huella en pantalla (distinto al 5G)', keywords: 'a32 4g a325 sm-a325m', cameraLayout: 'QUAD_SAMSUNG_LOOSE', cameraLayoutLabel: '4 aros sueltos sin isla', cameraCountLabel: '4 cámaras sueltas', fingerprintLocation: 'En pantalla', screenInches: '6.4"', connectorType: 'USB-C', networkVariants: '4G AMOLED (no 5G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A326B', commercialName: 'Samsung Galaxy A32 (5G)', variantNote: '5G: LCD TFT 6.5" con huella lateral (incompatible con 4G)', keywords: 'a32 5g a326 sm-a326b', cameraLayout: 'QUAD_SAMSUNG_LOOSE', cameraLayoutLabel: '4 aros sueltos sin isla', cameraCountLabel: '4 cámaras sueltas', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G LCD (no 4G)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A346M', commercialName: 'Samsung Galaxy A34 (5G)', variantNote: 'Super AMOLED 6.6" 120Hz; verificar versión M/E/B en flex', keywords: 'a34 5g a346 sm-a346m', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'En pantalla', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '5G (A346M/E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A356E', commercialName: 'Samsung Galaxy A35 (5G)', variantNote: 'Vidrio trasero + Key Island + lentes sueltos; distinto al A55', keywords: 'a35 5g a356 sm-a356e', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'En pantalla', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '5G (A356E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A366E', commercialName: 'Samsung Galaxy A36 (5G)', variantNote: 'Nuevo módulo isla vertical unificada; AMOLED 6.7"', keywords: 'a36 5g a366 sm-a366e', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.7"', connectorType: 'USB-C', networkVariants: '5G (A366E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A525M', commercialName: 'Samsung Galaxy A52 (4G)', variantNote: '4G: verificar versión de placa frente a A52 5G / A52s (SM-A528B)', keywords: 'a52 4g a525 sm-a525m', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '4G / 5G (A525 vs A528)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A528B', commercialName: 'Samsung Galaxy A52s (5G)', variantNote: '5G 120Hz; flex y sub-placa específicos del A52s', keywords: 'a52s 5g a528 sm-a528b', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G (A528B)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A536E', commercialName: 'Samsung Galaxy A53 (5G)', variantNote: 'Super AMOLED 6.5" 120Hz; sin jack 3.5mm', keywords: 'a53 5g a536 sm-a536e', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G (A536E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A546E', commercialName: 'Samsung Galaxy A54 (5G)', variantNote: 'Tapa de vidrio trasera y 3 lentes sueltos sin isla', keywords: 'a54 5g a546 sm-a546e', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'En pantalla', screenInches: '6.4"', connectorType: 'USB-C', networkVariants: '5G (A546E/B)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A556E', commercialName: 'Samsung Galaxy A55 (5G)', variantNote: 'Marco de aluminio con Key Island; distinto al A54', keywords: 'a55 5g a556 sm-a556e', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'En pantalla', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: '5G (A556E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-A566E', commercialName: 'Samsung Galaxy A56 (5G)', variantNote: 'Módulo isla vertical negro tipo cápsula; distinto al A55', keywords: 'a56 5g a566 sm-a566e', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.7"', connectorType: 'USB-C', networkVariants: '5G (A566E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-G991B', commercialName: 'Samsung Galaxy S21 (5G)', variantNote: 'Exynos global; módulo plano 6.2" con isla vertical pegada al marco', keywords: 's21 5g g991 sm-g991b', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.2"', connectorType: 'USB-C', networkVariants: '5G (G991B)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-G990E', commercialName: 'Samsung Galaxy S21 FE (5G)', variantNote: 'Fan Edition 6.4"; distinto al S21 estándar', keywords: 's21 fe g990 sm-g990e', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'En pantalla', screenInches: '6.4"', connectorType: 'USB-C', networkVariants: '5G (G990E)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-S711B', commercialName: 'Samsung Galaxy S23 FE (5G)', variantNote: '3 lentes sueltos verticales tipo S23; marco aluminio y vidrio trasero', keywords: 's23 fe s711 sm-s711b', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 cámaras sueltas', fingerprintLocation: 'En pantalla', screenInches: '6.4"', connectorType: 'USB-C', networkVariants: '5G (S711B)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-S918B', commercialName: 'Samsung Galaxy S23 Ultra', variantNote: 'Con S-Pen integrado, 5 aros sueltos y bordes curvos sutiles', keywords: 's23 ultra s918 sm-s918b', cameraLayout: 'QUAD_SAMSUNG_LOOSE', cameraLayoutLabel: '5 aros sueltos sin isla', cameraCountLabel: '4 cámaras + láser', fingerprintLocation: 'En pantalla', screenInches: '6.8"', connectorType: 'USB-C', networkVariants: '5G (S918B)' },
    { brand: 'SAMSUNG', brandLabel: 'Samsung', technicalCode: 'SM-S928B', commercialName: 'Samsung Galaxy S24 Ultra', variantNote: 'Marco de titanio y pantalla plana con S-Pen', keywords: 's24 ultra s928 sm-s928b', cameraLayout: 'QUAD_SAMSUNG_LOOSE', cameraLayoutLabel: '5 aros sueltos sin isla', cameraCountLabel: '4 cámaras + láser', fingerprintLocation: 'En pantalla', screenInches: '6.8"', connectorType: 'USB-C', networkVariants: '5G (S928B)' },
    // Motorola
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2053', commercialName: 'Moto E6s', variantNote: 'Micro-USB, doble cámara y huella trasera en logo M', keywords: 'moto e6s xt2053 xt2053-2', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en isla vertical', cameraCountLabel: '2 cámaras en isla', fingerprintLocation: 'Trasero', screenInches: '6.1"', connectorType: 'Micro-USB', networkVariants: 'Solo 4G (XT2053)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2095', commercialName: 'Moto G9 Power', variantNote: 'Batería 6000mAh; módulo grande 6.8" e isla cuadrada con huella trasera', keywords: 'moto g9 power xt2095', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (3+flash)', cameraCountLabel: '3 cámaras + flash', fingerprintLocation: 'Trasero', screenInches: '6.8"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2095)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2127', commercialName: 'Moto G10 / Moto G10 Power', variantNote: 'Verificar variante (XT2127-1 / XT2127-2); trasera texturizada', keywords: 'moto g10 power xt2127 xt2127-1 xt2127-2', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Trasero', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2127)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2129', commercialName: 'Moto G30', variantNote: 'Cámara 64MP cuádruple y huella trasera en logo Motorola', keywords: 'moto g30 xt2129 xt2129-1 xt2129-2', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Trasero', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2129)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2163', commercialName: 'Moto G31', variantNote: 'Pantalla OLED 6.4"; distinto al G41 en cámara/estabilizador', keywords: 'moto g31 xt2163 xt2163-4', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.4"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2163)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2173', commercialName: 'Moto G22', variantNote: 'IPS 90Hz con 4 cámaras; ojo con XT2239/E32s parecidos', keywords: 'moto g22 xt2173 xt2173-1 xt2173-2', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2173)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2221', commercialName: 'Moto G52', variantNote: 'pOLED 6.6" 90Hz muy delgado; incompatible con G32', keywords: 'moto g52 xt2221 xt2221-1 xt2221-2', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.6"', connectorType: 'USB-C', networkVariants: 'Solo 4G (pOLED)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2235', commercialName: 'Moto G32', variantNote: 'LCD IPS 6.5" 90Hz; distinto al G52 aunque el cuerpo sea similar (XT2235-2)', keywords: 'moto g32 xt2235 xt2235-2', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (LCD IPS)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2239', commercialName: 'Moto E22 / Moto E22i', variantNote: 'Doble cámara rectangular y altavoces Dolby Atmos', keywords: 'moto e22 e22i xt2239 xt2239-2', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en isla vertical', cameraCountLabel: '2 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2239)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2335', commercialName: 'Moto G23 / Moto G13', variantNote: 'XT2335-1/2 suele ser G23 (50MP); XT2331 es G13', keywords: 'moto g23 g13 xt2335 xt2335-1 xt2335-2', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (XT2335)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2343', commercialName: 'Moto G54 (5G)', variantNote: '5G con eSIM/5G; módulo 6.5" 120Hz con doble cámara en isla', keywords: 'moto g54 5g xt2343 xt2343-2', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en isla vertical', cameraCountLabel: '2 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: '5G (XT2343)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2417', commercialName: 'Moto G24 / Moto G24 Power', variantNote: 'Verificar variante Power (batería 6000mAh más gruesa)', keywords: 'moto g24 power xt2417 xt2417-2', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en isla vertical', cameraCountLabel: '2 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.56"', connectorType: 'USB-C', networkVariants: '4G (XT2417)' },
    { brand: 'MOTOROLA', brandLabel: 'Motorola', technicalCode: 'XT2429', commercialName: 'Moto G85 (5G)', variantNote: 'Pantalla pOLED curva 6.67" con huella en pantalla', keywords: 'moto g85 5g xt2429', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en isla integrada', cameraCountLabel: '2 cámaras integradas', fingerprintLocation: 'En pantalla', screenInches: '6.67"', connectorType: 'USB-C', networkVariants: '5G (pOLED curva)' },
    // Xiaomi / Redmi / POCO
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: 'M2006C3LG', commercialName: 'Xiaomi Redmi 9A', variantNote: 'Micro-USB, una cámara trasera; distinto al 9C (huella)', keywords: 'redmi 9a m2006c3lg', cameraLayout: 'SINGLE_CORNER', cameraLayoutLabel: '1 cámara en tira', cameraCountLabel: '1 cámara + flash', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.53"', connectorType: 'Micro-USB', networkVariants: 'Solo 4G (M2006C3LG)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: 'M2006C3MG', commercialName: 'Xiaomi Redmi 9C', variantNote: 'Micro-USB con lector de huellas trasero', keywords: 'redmi 9c m2006c3mg', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo cuadrado (3+flash)', cameraCountLabel: '3 cámaras en cuadro', fingerprintLocation: 'Trasero', screenInches: '6.53"', connectorType: 'Micro-USB', networkVariants: 'Solo 4G (M2006C3MG)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: 'M2010J19CG', commercialName: 'POCO M3 / Redmi 9T', variantNote: 'M2010J19CG = POCO M3 (6000mAh); J19SY = Redmi 9T', keywords: 'poco m3 redmi 9t m2010j19cg', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: 'Módulo vertical grande', cameraCountLabel: '3/4 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.53"', connectorType: 'USB-C', networkVariants: '4G (6000mAh)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '21061119AG', commercialName: 'Xiaomi Redmi 10 (4G)', variantNote: 'MediaTek Helio G88; distinto al Redmi 10 2022 / 10C', keywords: 'redmi 10 21061119ag', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.5"', connectorType: 'USB-C', networkVariants: 'Solo 4G (21061119AG)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '2201117TG', commercialName: 'Xiaomi Redmi Note 11 (4G)', variantNote: 'AMOLED 6.43" (no confundir con Note 11S ni Note 11 Pro 5G)', keywords: 'redmi note 11 4g 2201117tg', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo rectangular (4 lentes)', cameraCountLabel: '4 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.43"', connectorType: 'USB-C', networkVariants: '4G AMOLED (no Pro)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '2201116TG', commercialName: 'Xiaomi Redmi Note 11 Pro (5G)', variantNote: 'AMOLED 6.67" 120Hz; distinto tamaño al Note 11 normal', keywords: 'redmi note 11 pro 5g 2201116tg', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla vertical', cameraCountLabel: '3 cámaras + flash', fingerprintLocation: 'Lateral (botón)', screenInches: '6.67"', connectorType: 'USB-C', networkVariants: '5G (2201116TG)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '220333QAG', commercialName: 'Xiaomi Redmi 10C', variantNote: 'Isla cuadrada grande con huella incluida dentro del módulo', keywords: 'redmi 10c 220333qag', cameraLayout: 'SQUARE_ISLAND_REAR_FP', cameraLayoutLabel: 'Isla grande con huella', cameraCountLabel: '2 cámaras + huella', fingerprintLocation: 'Trasero', screenInches: '6.71"', connectorType: 'USB-C', networkVariants: 'Solo 4G (220333QAG)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '22120RN86G', commercialName: 'Xiaomi Redmi 12C', variantNote: 'Micro-USB y huella dentro del módulo trasero rayado', keywords: 'redmi 12c 22120rn86g', cameraLayout: 'SQUARE_ISLAND_REAR_FP', cameraLayoutLabel: 'Isla grande con huella', cameraCountLabel: '2 cámaras + huella', fingerprintLocation: 'Trasero', screenInches: '6.71"', connectorType: 'Micro-USB', networkVariants: 'Solo 4G (Micro-USB)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '23021RAA2Y', commercialName: 'Xiaomi Redmi Note 12 (4G)', variantNote: '4G Snapdragon 685; distinto al Note 12 5G en placa/cámara', keywords: 'redmi note 12 4g 23021raa2y', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en isla rectangular', cameraCountLabel: '3 cámaras en isla', fingerprintLocation: 'Lateral (botón)', screenInches: '6.67"', connectorType: 'USB-C', networkVariants: '4G (incomp. con 5G)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '23053RN02A', commercialName: 'Xiaomi Redmi 12 (4G)', variantNote: 'Tapa trasera de vidrio y lentes sueltos sin isla', keywords: 'redmi 12 4g 23053rn02a', cameraLayout: 'TRIPLE_VERTICAL_LOOSE', cameraLayoutLabel: '3 lentes sueltos sin isla', cameraCountLabel: '3 lentes sueltos', fingerprintLocation: 'Lateral (botón)', screenInches: '6.79"', connectorType: 'USB-C', networkVariants: '4G (23053RN02A)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '23106RN0DA', commercialName: 'Xiaomi Redmi 13C / POCO C65', variantNote: 'USB-C, 50MP; comparten repuestos base 13C y C65', keywords: 'redmi 13c poco c65 23106rn0da', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en módulo cuadrado', cameraCountLabel: '3 cámaras en módulo', fingerprintLocation: 'Lateral (botón)', screenInches: '6.74"', connectorType: 'USB-C', networkVariants: '4G (13C / C65)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '23129RAA4G', commercialName: 'Xiaomi Redmi Note 13 (4G)', variantNote: '4G: huella en pantalla AMOLED; distinto al Note 13 5G (huella lateral)', keywords: 'redmi note 13 4g 23129raa4g', cameraLayout: 'TRIPLE_VERTICAL_ISLAND', cameraLayoutLabel: '3 lentes en módulo cuadrado', cameraCountLabel: '3 cámaras en cuadro', fingerprintLocation: 'En pantalla', screenInches: '6.67"', connectorType: 'USB-C', networkVariants: '4G AMOLED (no 5G)' },
    { brand: 'XIAOMI', brandLabel: 'Xiaomi / Redmi / POCO', technicalCode: '2312DRA50G', commercialName: 'Xiaomi Redmi Note 13 Pro (5G)', variantNote: 'Cámara 200MP y pantalla 1.5K; distinto al 4G', keywords: 'redmi note 13 pro 5g 2312dra50g', cameraLayout: 'QUAD_RECTANGULAR_ISLAND', cameraLayoutLabel: 'Módulo cuadrado (3+flash)', cameraCountLabel: '3 cámaras + flash', fingerprintLocation: 'En pantalla', screenInches: '6.67"', connectorType: 'USB-C', networkVariants: '5G (2312DRA50G)' },
    // iPhone
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A1865', commercialName: 'iPhone X (Global / Qualcomm)', variantNote: 'También A1901 (GSM); revisar bandeja SIM para confirmar', keywords: 'iphone x a1865 a1901', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en cápsula vertical', cameraCountLabel: '2 cámaras cápsula', fingerprintLocation: 'Sin huella / Face ID', screenInches: '5.8"', connectorType: 'Lightning', networkVariants: '4G LTE (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A1901', commercialName: 'iPhone X (GSM)', variantNote: 'Módulo OLED 5.8" idéntico al A1865; distinta placa base', keywords: 'iphone x gsm a1901', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en cápsula vertical', cameraCountLabel: '2 cámaras cápsula', fingerprintLocation: 'Sin huella / Face ID', screenInches: '5.8"', connectorType: 'Lightning', networkVariants: '4G GSM (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2101', commercialName: 'iPhone XS Max', variantNote: 'OLED 6.5"; no compatible con 11 Pro Max', keywords: 'iphone xs max a2101', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes en cápsula vertical', cameraCountLabel: '2 cámaras cápsula', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.5"', connectorType: 'Lightning', networkVariants: '4G LTE (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2105', commercialName: 'iPhone XR', variantNote: 'LCD 6.1" con 1 cámara trasera; distinto al iPhone 11', keywords: 'iphone xr a2105', cameraLayout: 'SINGLE_CORNER', cameraLayoutLabel: '1 cámara en esquina', cameraCountLabel: '1 cámara grande', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '4G LTE (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2111', commercialName: 'iPhone 11 (USA / América)', variantNote: 'LCD 6.1" con doble cámara vertical en isla cuadrada', keywords: 'iphone 11 a2111 a2221', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes verticales en isla', cameraCountLabel: '2 cámaras vert.', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '4G LTE (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2221', commercialName: 'iPhone 11 (Global)', variantNote: 'Comparte pantalla y batería con A2111', keywords: 'iphone 11 global a2221', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes verticales en isla', cameraCountLabel: '2 cámaras vert.', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '4G LTE (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2403', commercialName: 'iPhone 12 (Global)', variantNote: 'Bordes rectos + OLED 6.1"; batería distinta al 12 Pro', keywords: 'iphone 12 a2403', cameraLayout: 'DUAL_VERTICAL_ISLAND', cameraLayoutLabel: '2 lentes verticales en isla', cameraCountLabel: '2 cámaras vert.', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '5G (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2407', commercialName: 'iPhone 12 Pro (Global)', variantNote: 'Triple cámara + LiDAR y marco de acero inoxidable', keywords: 'iphone 12 pro a2407', cameraLayout: 'TRIPLE_TRIANGLE_PRO', cameraLayoutLabel: '3 lentes triángulo + LiDAR', cameraCountLabel: '3 cámaras + LiDAR', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '5G (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2633', commercialName: 'iPhone 13 (Global)', variantNote: '2 cámaras en diagonal y notch más angosto que el iPhone 12', keywords: 'iphone 13 a2633', cameraLayout: 'DUAL_DIAGONAL_ISLAND', cameraLayoutLabel: '2 lentes en diagonal (isla)', cameraCountLabel: '2 cámaras diag.', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '5G (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2638', commercialName: 'iPhone 13 Pro (Global)', variantNote: 'ProMotion 120Hz con 3 lentes grandes + LiDAR', keywords: 'iphone 13 pro a2638', cameraLayout: 'TRIPLE_TRIANGLE_PRO', cameraLayoutLabel: '3 lentes triángulo + LiDAR', cameraCountLabel: '3 cámaras + LiDAR', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '5G (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2882', commercialName: 'iPhone 14 (Global)', variantNote: 'Tapa trasera desmontable por separado (a diferencia del 13)', keywords: 'iphone 14 a2882', cameraLayout: 'DUAL_DIAGONAL_ISLAND', cameraLayoutLabel: '2 lentes en diagonal (isla)', cameraCountLabel: '2 cámaras diag.', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '5G (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A2890', commercialName: 'iPhone 14 Pro (Global)', variantNote: 'Dynamic Island y cámara 48MP', keywords: 'iphone 14 pro a2890', cameraLayout: 'TRIPLE_TRIANGLE_PRO', cameraLayoutLabel: '3 lentes triángulo + LiDAR', cameraCountLabel: '3 cámaras + LiDAR', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'Lightning', networkVariants: '5G (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A3090', commercialName: 'iPhone 15 (Global)', variantNote: 'Puerto USB-C y Dynamic Island con vidrio trasero mate', keywords: 'iphone 15 a3090', cameraLayout: 'DUAL_DIAGONAL_ISLAND', cameraLayoutLabel: '2 lentes en diagonal (isla)', cameraCountLabel: '2 cámaras diag.', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.1"', connectorType: 'USB-C', networkVariants: '5G USB-C (Face ID)' },
    { brand: 'IPHONE', brandLabel: 'iPhone', technicalCode: 'A3106', commercialName: 'iPhone 15 Pro Max (Global)', variantNote: 'Marco de titanio, USB-C y botón de Acción', keywords: 'iphone 15 pro max a3106', cameraLayout: 'TRIPLE_TRIANGLE_PRO', cameraLayoutLabel: '3 lentes triángulo + LiDAR', cameraCountLabel: '3 cámaras + LiDAR', fingerprintLocation: 'Sin huella / Face ID', screenInches: '6.7"', connectorType: 'USB-C', networkVariants: '5G USB-C (Titanio)' }
  ];

  function normalizeModelCode(raw) {
    return String(raw || '')
      .trim()
      .toUpperCase()
      .replace(/[-\s]/g, '');
  }

  function searchModelCatalog(query, brandFilter) {
    const codeQuery = normalizeModelCode(query);
    const textQuery = String(query || '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
    const activeBrand = brandFilter && brandFilter !== 'ALL' ? String(brandFilter).toUpperCase() : 'ALL';

    return MODEL_TECH_CATALOG.filter((item) => {
      if (activeBrand !== 'ALL' && item.brand !== activeBrand) return false;
      if (!codeQuery) return true;
      const itemCodeNorm = normalizeModelCode(item.technicalCode);
      const commercialNorm = item.commercialName
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase();
      const keywordsNorm = item.keywords
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase();
      const variantNorm = item.variantNote
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase();
      return (
        itemCodeNorm.includes(codeQuery) ||
        (itemCodeNorm.length >= 5 && codeQuery.includes(itemCodeNorm)) ||
        commercialNorm.includes(textQuery) ||
        keywordsNorm.includes(textQuery) ||
        normalizeModelCode(item.keywords).includes(codeQuery) ||
        variantNorm.includes(textQuery) ||
        item.brandLabel.toLowerCase().includes(textQuery)
      );
    });
  }

  function buildModelRealPhotoSearchUrl(entry) {
    const query = `${entry && entry.commercialName ? entry.commercialName : ''} ${entry && entry.technicalCode ? entry.technicalCode : ''} back`.trim();
    return `https://www.google.com/search?tbm=isch&q=${encodeURIComponent(query)}`;
  }

  const GEMINI_MODEL_IDENTIFY_PROMPT = [
    'Eres un técnico experto en reparación de celulares en Argentina y Latinoamérica.',
    'Analiza la foto del teléfono (parte trasera, módulo de cámaras, marco lateral, bandeja o frente) e identifica los 3 modelos comerciales MÁS PROBABLES.',
    'Diferencia explícitamente versiones 4G vs 5G o variantes parecidas cuando afecten repuestos (módulo/pantalla/pin de carga).',
    'Responde EXCLUSIVAMENTE con un JSON válido (sin texto adicional) con esta estructura exacta:',
    '{"candidates":[{"brand":"Samsung","commercialName":"Samsung Galaxy A14 (4G)","technicalCode":"SM-A145M","confidence":"Alta","visualCues":"3 lentes verticales sin isla, flash lateral y huella en botón lateral."}]}',
    'Devuelve siempre exactamente 3 opciones ordenadas de mayor a menor probabilidad en español técnico.'
  ].join(' ');

  function parseGeminiModelCandidates(rawText) {
    let text = String(rawText || '').trim();
    if (!text) return [];
    if (text.startsWith('```')) {
      text = text.replace(/^```(?:json|JSON)?\s*/i, '');
      const endFence = text.lastIndexOf('```');
      if (endFence >= 0) text = text.slice(0, endFence);
      text = text.trim();
    }
    if (!text.startsWith('{') && !text.startsWith('[')) {
      const firstObj = text.indexOf('{');
      const firstArr = text.indexOf('[');
      const starts = [firstObj, firstArr].filter((i) => i >= 0);
      if (starts.length) {
        text = text.slice(Math.min(...starts)).trim();
      }
    }
    let parsed;
    try {
      parsed = JSON.parse(text);
    } catch (_e) {
      return [];
    }
    const list = Array.isArray(parsed)
      ? parsed
      : parsed && Array.isArray(parsed.candidates)
        ? parsed.candidates
        : [];
    return list
      .map((item) => {
        if (!item || !item.commercialName) return null;
        return {
          brand: String(item.brand || 'Equipo').trim() || 'Equipo',
          commercialName: String(item.commercialName || '').trim(),
          technicalCode: String(item.technicalCode || 'Verificar etiqueta').trim() || 'Verificar etiqueta',
          confidence: String(item.confidence || 'Media').trim() || 'Media',
          visualCues: String(item.visualCues || 'Verifica posición de cámaras, flash y sensor de huella.').trim()
        };
      })
      .filter(Boolean)
      .slice(0, 3);
  }

  function loadGeminiPhotoApiKey() {
    try {
      if (typeof localStorage === 'undefined') return '';
      return String(localStorage.getItem(GEMINI_PHOTO_API_KEY_STORAGE_KEY) || '').trim();
    } catch (_e) {
      return '';
    }
  }

  function saveGeminiPhotoApiKey(apiKey) {
    const clean = String(apiKey || '').trim();
    try {
      if (typeof localStorage !== 'undefined') {
        if (clean) {
          localStorage.setItem(GEMINI_PHOTO_API_KEY_STORAGE_KEY, clean);
        } else {
          localStorage.removeItem(GEMINI_PHOTO_API_KEY_STORAGE_KEY);
        }
      }
    } catch (_e) {
      // ignore storage errors
    }
    return clean;
  }

  // ==================== Multi-Engine AI Helpers (Offline WebLLM/Transformers + Ollama + Gemini) ====================
  const WORKSHOP_AI_SYSTEM_PROMPT =
    'Eres un técnico especialista senior en reparación de celulares (microsoldadura, diagnóstico de líneas VBAT/VCC_MAIN, PMIC, carga, backlight, humedad y software Android/iOS). Responde en español técnico claro, directo y estructurado por pasos de medición y precaución.';

  const WHATSAPP_QUOTE_SYSTEM_PROMPT =
    'Eres el encargado de atención al cliente de un taller profesional de reparación de celulares. Redacta mensajes de presupuesto cordiales, breves y claros para enviar por WhatsApp en español rioplatense/latinoamericano. Incluye el equipo, reparación sugerida, repuesto si aplica, precio, demora estimada y garantía. No inventes datos que no estén en el pedido.';

  function normalizeOllamaBaseUrl(rawUrl) {
    let trimmed = String(rawUrl || '').trim();
    if (!trimmed) return DEFAULT_OLLAMA_BASE_URL;
    if (!/^https?:\/\//i.test(trimmed)) {
      trimmed = `http://${trimmed}`;
    }
    return trimmed.replace(/\/+$/, '');
  }

  function loadAiEngineSettings() {
    const defaults = {
      mode: 'offline_web', // 'offline_web' | 'ollama' | 'gemini'
      offlineModelId: WEB_OFFLINE_MODELS[0].id,
      ollamaBaseUrl: DEFAULT_OLLAMA_BASE_URL,
      ollamaModelName: '',
      geminiApiKey: loadGeminiPhotoApiKey()
    };
    try {
      if (typeof localStorage === 'undefined') return defaults;
      const raw = localStorage.getItem(AI_ENGINE_SETTINGS_STORAGE_KEY);
      if (!raw) return defaults;
      const parsed = JSON.parse(raw);
      const mode =
        parsed && (parsed.mode === 'offline_web' || parsed.mode === 'ollama' || parsed.mode === 'gemini')
          ? parsed.mode
          : 'offline_web';
      return {
        mode,
        offlineModelId: String((parsed && parsed.offlineModelId) || WEB_OFFLINE_MODELS[0].id).trim() || WEB_OFFLINE_MODELS[0].id,
        ollamaBaseUrl: normalizeOllamaBaseUrl(parsed && parsed.ollamaBaseUrl),
        ollamaModelName: String((parsed && parsed.ollamaModelName) || '').trim(),
        geminiApiKey: loadGeminiPhotoApiKey()
      };
    } catch (_e) {
      return defaults;
    }
  }

  function saveAiEngineSettings(patch) {
    const current = loadAiEngineSettings();
    const next = {
      ...current,
      ...(patch || {}),
      ollamaBaseUrl: normalizeOllamaBaseUrl((patch && patch.ollamaBaseUrl) != null ? patch.ollamaBaseUrl : current.ollamaBaseUrl)
    };
    if (patch && patch.geminiApiKey !== undefined) {
      next.geminiApiKey = saveGeminiPhotoApiKey(patch.geminiApiKey);
    }
    try {
      if (typeof localStorage !== 'undefined') {
        localStorage.setItem(
          AI_ENGINE_SETTINGS_STORAGE_KEY,
          JSON.stringify({
            mode: next.mode,
            offlineModelId: next.offlineModelId,
            ollamaBaseUrl: next.ollamaBaseUrl,
            ollamaModelName: next.ollamaModelName
          })
        );
      }
    } catch (_e) {
      // ignore storage errors
    }
    return next;
  }

  function getAiEngineDisplayBadge(settings) {
    const cfg = settings || loadAiEngineSettings();
    if (cfg.mode === 'ollama') {
      return cfg.ollamaModelName ? `Ollama (${cfg.ollamaModelName})` : 'Ollama Local';
    }
    if (cfg.mode === 'gemini') {
      return 'Gemini Nube';
    }
    return 'IA Offline Web';
  }

  function buildDiagnosticChatPrompt(deviceModel, reportedIssue, question) {
    const parts = [];
    if (String(deviceModel || '').trim()) parts.push(`Equipo: ${String(deviceModel).trim()}`);
    if (String(reportedIssue || '').trim()) parts.push(`Falla reportada: ${String(reportedIssue).trim()}`);
    parts.push(`Consulta del técnico: ${String(question || '').trim()}`);
    return parts.join('\n');
  }

  function buildWhatsAppQuotePrompt(input) {
    const src = input || {};
    const lines = [
      'Redacta un presupuesto profesional listo para copiar o enviar por WhatsApp con estos datos:',
      `- Cliente: ${String(src.clientName || '').trim() || 'Estimado/a cliente'}`,
      `- Equipo: ${String(src.deviceModel || '').trim() || 'tu equipo'}`,
      `- Falla / reparación: ${String(src.repairSummary || '').trim() || 'Revisión y reparación técnica'}`
    ];
    if (String(src.sparePartName || '').trim()) {
      lines.push(`- Repuesto a utilizar: ${String(src.sparePartName).trim()}`);
    }
    lines.push(`- Presupuesto estimado: ${String(src.totalPriceLabel || '').trim() || 'A confirmar tras diagnóstico'}`);
    lines.push(`- Demora aproximada: ${String(src.estimatedDelay || '').trim() || '24 a 48 hs hábiles'}`);
    lines.push(`- Garantía del trabajo: ${Math.max(0, Number(src.warrantyDays || 30))} días`);
    lines.push('Formato: saludo amable, resumen claro en 3 o 4 líneas, precio y demora, y cierre preguntando si confirma para avanzar.');
    return lines.join('\n');
  }

  function buildFallbackWhatsAppQuote(input) {
    const src = input || {};
    const client = String(src.clientName || '').trim() || 'Hola';
    const device = String(src.deviceModel || '').trim() || 'tu equipo';
    const repair = String(src.repairSummary || '').trim() || 'revisión y reparación técnica';
    const part = String(src.sparePartName || '').trim();
    const price = String(src.totalPriceLabel || '').trim() || 'A confirmar';
    const delay = String(src.estimatedDelay || '').trim() || '24 a 48 hs';
    const warranty = Math.max(0, Number(src.warrantyDays != null ? src.warrantyDays : 30));

    const lines = [
      client === 'Hola' ? '¡Hola! Te acercamos el presupuesto desde el taller:' : `¡Hola ${client}! Te acercamos el presupuesto desde el taller:`,
      `• Equipo: ${device}`,
      `• Trabajo / falla: ${repair}`
    ];
    if (part) lines.push(`• Repuesto: ${part}`);
    lines.push(`• Total estimado: ${price}`);
    lines.push(`• Demora aproximada: ${delay}`);
    if (warranty > 0) lines.push(`• Garantía escrita: ${warranty} días sobre el trabajo realizado.`);
    lines.push('¿Confirmás el presupuesto así avanzamos con la reparación? ¡Muchas gracias!');
    return lines.join('\n');
  }

  function buildOfflineWorkshopDiagnosticReply(deviceModel, reportedIssue, question) {
    const contextText = `${deviceModel || ''} ${reportedIssue || ''} ${question || ''}`.toLowerCase();
    const header = deviceModel ? `📋 Guía rápida para ${String(deviceModel).trim()}` : '📋 Guía técnica de taller';

    if (contextText.includes('vbat') || contextText.includes('corto') || contextText.includes('consumo')) {
      return `${header}\n1) Medición inicial: desconecta batería y flex secundarios; mide caída de tensión (escala diodo) en el conector FPC de batería y VBUS.\n2) Fuente de laboratorio: inyecta 3.8V–4.0V con límite 1.5A en VBAT; si hay consumo inicial sin presionar Power, revisa condensadores cerámicos cercanos al PMIC y RF con cámara térmica o alcohol/rosin.\n3) Si el consumo aparece solo al presionar Power (ej. 80–150 mA fijo), verifica líneas secundarias LDO, reloj o comunicación I2C/PMIC.`;
    }
    if (contextText.includes('mojado') || contextText.includes('agua') || contextText.includes('humedad') || contextText.includes('backlight')) {
      return `${header}\n1) ¡No conectar cargador ni batería hasta limpiar! Desarma completo y lava la placa con alcohol isopropílico o cuba ultrasónica.\n2) Backlight / imagen: inspecciona bajo microscopio el conector FPC del display (pines sulfatados), bobina elevadora, diodo Schottky y condensador de salida ánodo (~15V–24V).\n3) Revisa también el circuito de carga/OVP por sulfatación en pines de VBUS.`;
    }
    if (contextText.includes('carga') || contextText.includes('0.00') || contextText.includes('usb') || contextText.includes('pin')) {
      return `${header}\n1) Test USB-C / Pin: mide con USB tester (debería pasar de 0.00A a ~0.45A–1.8A). Verifica voltaje VBUS (5V) en el test point de la subplaca.\n2) Mide caída de tensión en líneas D+, D- y CC1/CC2 respecto a masa; si una línea marca OL (abierta) o 0.00V, el daño está en el flex main, pin de carga o filtro/IC OVP.\n3) Prueba con una batería cargada al >3.8V antes de reemplazar el IC de carga.`;
    }
    if (contextText.includes('edl') || contextText.includes('download') || contextText.includes('dfu') || contextText.includes('software') || contextText.includes('bootloop')) {
      return `${header}\n1) Samsung (Download Mode): apaga el equipo, mantén Vol+ y Vol- juntos y conecta el cable USB a la PC (en chips recientes).\n2) Qualcomm (EDL 9008): si no entra por ADB ('adb reboot edl'), utiliza cable EDL o puente en los Test Points dedicados de la placa sin batería.\n3) iPhone (DFU): varía según generación (en iPhone 8 o superior: Vol+ rápido, Vol- rápido, mantén Power hasta pantalla negra y combina Power + Vol- 5s, suelta Power y sostén Vol- 10s).`;
    }
    return `${header}\n1) Inspección visual y consumo: registra consumo en fuente regulada al conectar (sin Power) y al dar pulso de encendido.\n2) Descarta periféricos: desconecta cámaras, subplaca y flex de pantalla para aislar si el bloqueo viene de placa madre o módulo externo.\n3) Verifica voltajes básicos: batería (>3.75V), VBUS (5.0V en puerto) y líneas de encendido PWRKEY.\n💡 Consejo: si deseas respuestas con LLM completo en este navegador, descarga el modelo WebLLM en Ajustes → IA o conecta Ollama / Gemini.`;
  }

  async function fetchOllamaTags(fetchFn, rawBaseUrl) {
    const baseUrl = normalizeOllamaBaseUrl(rawBaseUrl);
    const res = await fetchFn(`${baseUrl}/api/tags`, { method: 'GET' });
    const text = await res.text();
    if (!res.ok) {
      throw new Error(`Ollama respondió HTTP ${res.status}${text ? `: ${text.slice(0, 100)}` : ''}`);
    }
    const parsed = JSON.parse(text || '{}');
    const models = Array.isArray(parsed.models) ? parsed.models : [];
    return models
      .map((m) => ({
        name: String((m && m.name) || '').trim(),
        sizeMb: m && m.size ? Math.round(Number(m.size) / (1024 * 1024)) : 0
      }))
      .filter((m) => m.name);
  }

  async function askOllamaChat(fetchFn, rawBaseUrl, modelName, systemPrompt, userPrompt, history = []) {
    const baseUrl = normalizeOllamaBaseUrl(rawBaseUrl);
    const cleanModel = String(modelName || '').trim();
    if (!cleanModel) {
      throw new Error('Selecciona o escribe un modelo instalado en Ollama (ej. llama3.2, qwen2.5:3b).');
    }
    const messages = [{ role: 'system', content: systemPrompt }];
    (history || []).slice(-6).forEach((msg) => {
      if (msg && msg.text) {
        messages.push({ role: msg.role === 'user' ? 'user' : 'assistant', content: String(msg.text) });
      }
    });
    messages.push({ role: 'user', content: String(userPrompt || '') });

    const chatRes = await fetchFn(`${baseUrl}/api/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ model: cleanModel, messages, stream: false })
    });
    if (chatRes.status === 404) {
      const combinedPrompt = `${systemPrompt}\n\n${messages
        .filter((m) => m.role !== 'system')
        .map((m) => `${m.role === 'user' ? 'Técnico' : 'Asistente'}: ${m.content}`)
        .join('\n')}\nAsistente:`;
      const genRes = await fetchFn(`${baseUrl}/api/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ model: cleanModel, prompt: combinedPrompt, stream: false })
      });
      const genData = await genRes.json().catch(() => ({}));
      if (!genRes.ok) {
        throw new Error(genData.error || `Ollama /api/generate HTTP ${genRes.status}`);
      }
      const reply = String(genData.response || '').trim();
      if (!reply) throw new Error('Ollama devolvió una respuesta vacía.');
      return { text: reply, engineLabel: `Ollama (${cleanModel})` };
    }

    const chatData = await chatRes.json().catch(() => ({}));
    if (!chatRes.ok) {
      throw new Error(chatData.error || `Ollama /api/chat HTTP ${chatRes.status}`);
    }
    const reply = String((chatData.message && chatData.message.content) || chatData.response || '').trim();
    if (!reply) throw new Error('Ollama devolvió una respuesta vacía.');
    return { text: reply, engineLabel: `Ollama (${cleanModel})` };
  }

  async function askGeminiText(fetchFn, apiKey, systemPrompt, userPrompt, history = []) {
    const cleanKey = String(apiKey || '').trim();
    if (!cleanKey) {
      throw new Error('Configura tu API Key gratuita de Gemini en Ajustes → Inteligencia Artificial.');
    }
    const contents = [];
    (history || []).slice(-6).forEach((msg) => {
      if (msg && msg.text) {
        contents.push({
          role: msg.role === 'user' ? 'user' : 'model',
          parts: [{ text: String(msg.text) }]
        });
      }
    });
    contents.push({ role: 'user', parts: [{ text: String(userPrompt || '') }] });

    const { res, data } = await requestGeminiPhotoWithFallback(fetchFn, cleanKey, {
      systemInstruction: { parts: [{ text: systemPrompt }] },
      contents,
      generationConfig: { temperature: 0.35 }
    });
    if (!res.ok) {
      const msg = (data && data.error && data.error.message) || `HTTP ${res.status}`;
      throw new Error(
        res.status === 429
          ? 'Se alcanzó el límite temporal gratuito de Gemini. Cambia a IA Offline u Ollama Local o espera unos segundos.'
          : `Error Gemini (${msg})`
      );
    }
    const reply =
      data &&
      data.candidates &&
      data.candidates[0] &&
      data.candidates[0].content &&
      Array.isArray(data.candidates[0].content.parts)
        ? (data.candidates[0].content.parts.find((p) => p && p.text) || {}).text || ''
        : '';
    if (!String(reply).trim()) {
      throw new Error('Gemini no devolvió contenido legible.');
    }
    return { text: String(reply).trim(), engineLabel: 'Gemini Nube' };
  }

  const webOfflineRuntime = {
    status: 'idle', // 'idle' | 'loading' | 'ready' | 'fallback' | 'error'
    progressPct: 0,
    progressText: '',
    loadedModelId: '',
    backendKind: '', // 'webllm' | 'transformers'
    engine: null,
    errorMessage: ''
  };

  function isWebGpuAvailable() {
    return typeof navigator !== 'undefined' && Boolean(navigator.gpu);
  }

  async function preloadWebOfflineModel(modelId, onStatusChange) {
    const spec = WEB_OFFLINE_MODELS.find((m) => m.id === modelId) || WEB_OFFLINE_MODELS[0];
    webOfflineRuntime.status = 'loading';
    webOfflineRuntime.progressPct = 5;
    webOfflineRuntime.progressText = `Preparando ${spec.name}...`;
    webOfflineRuntime.errorMessage = '';
    if (typeof onStatusChange === 'function') onStatusChange();

    if (isWebGpuAvailable()) {
      try {
        const webllm = await import('https://esm.run/@mlc-ai/web-llm');
        const engine = await webllm.CreateMLCEngine(spec.id, {
          initProgressCallback: (report) => {
            const pct = report && typeof report.progress === 'number' ? Math.round(report.progress * 100) : webOfflineRuntime.progressPct;
            webOfflineRuntime.progressPct = Math.max(5, Math.min(100, pct));
            webOfflineRuntime.progressText = (report && report.text) || `Descargando ${spec.name} (${webOfflineRuntime.progressPct}%)`;
            if (typeof onStatusChange === 'function') onStatusChange();
          }
        });
        webOfflineRuntime.engine = engine;
        webOfflineRuntime.backendKind = 'webllm';
        webOfflineRuntime.loadedModelId = spec.id;
        webOfflineRuntime.status = 'ready';
        webOfflineRuntime.progressPct = 100;
        webOfflineRuntime.progressText = `${spec.name} listo en caché (WebGPU) ✓`;
        if (typeof onStatusChange === 'function') onStatusChange();
        return true;
      } catch (_webllmErr) {
        // Fall through to Transformers.js attempt
      }
    }

    try {
      webOfflineRuntime.progressText = `Cargando ${spec.transformersId} con Transformers.js...`;
      if (typeof onStatusChange === 'function') onStatusChange();
      const transformers = await import('https://cdn.jsdelivr.net/npm/@huggingface/transformers@3.3.3');
      const generator = await transformers.pipeline('text-generation', spec.transformersId, {
        progress_callback: (info) => {
          if (info && typeof info.progress === 'number') {
            webOfflineRuntime.progressPct = Math.max(10, Math.min(99, Math.round(info.progress)));
            webOfflineRuntime.progressText = `Descargando pesos en caché (${webOfflineRuntime.progressPct}%)`;
            if (typeof onStatusChange === 'function') onStatusChange();
          }
        }
      });
      webOfflineRuntime.engine = generator;
      webOfflineRuntime.backendKind = 'transformers';
      webOfflineRuntime.loadedModelId = spec.id;
      webOfflineRuntime.status = 'ready';
      webOfflineRuntime.progressPct = 100;
      webOfflineRuntime.progressText = 'Modelo Transformers.js listo en caché ✓';
      if (typeof onStatusChange === 'function') onStatusChange();
      return true;
    } catch (tfErr) {
      webOfflineRuntime.engine = null;
      webOfflineRuntime.backendKind = '';
      webOfflineRuntime.status = 'fallback';
      webOfflineRuntime.progressPct = 0;
      webOfflineRuntime.progressText =
        'Tu navegador/conexión usará el respaldo técnico offline inteligente (o conecta Ollama / Gemini).';
      webOfflineRuntime.errorMessage = (tfErr && tfErr.message) || 'No se pudo inicializar WebGPU/WASM.';
      if (typeof onStatusChange === 'function') onStatusChange();
      return false;
    }
  }

  async function askWebOfflineModel(settings, systemPrompt, userPrompt, history, fallbackBuilder) {
    if (webOfflineRuntime.engine && webOfflineRuntime.status === 'ready') {
      if (webOfflineRuntime.backendKind === 'webllm') {
        const messages = [{ role: 'system', content: systemPrompt }];
        (history || []).slice(-4).forEach((m) => {
          if (m && m.text) messages.push({ role: m.role === 'user' ? 'user' : 'assistant', content: String(m.text) });
        });
        messages.push({ role: 'user', content: String(userPrompt || '') });
        const out = await webOfflineRuntime.engine.chat.completions.create({
          messages,
          temperature: 0.35,
          max_tokens: 512
        });
        const text = String((out && out.choices && out.choices[0] && out.choices[0].message && out.choices[0].message.content) || '').trim();
        if (text) {
          return { text, engineLabel: 'WebLLM Offline (WebGPU)' };
        }
      } else if (webOfflineRuntime.backendKind === 'transformers') {
        const prompt = `${systemPrompt}\n\nUsuario: ${userPrompt}\nAsistente:`;
        const out = await webOfflineRuntime.engine(prompt, { max_new_tokens: 320, do_sample: false });
        const generated = Array.isArray(out) && out[0] ? String(out[0].generated_text || '') : '';
        const cleaned = generated.includes('Asistente:') ? generated.split('Asistente:').pop().trim() : generated.trim();
        if (cleaned) {
          return { text: cleaned, engineLabel: 'Transformers.js Offline' };
        }
      }
    }
    return {
      text: fallbackBuilder(),
      engineLabel: `IA Offline (Respaldo Taller${settings && settings.offlineModelId ? '' : ''})`
    };
  }

  async function runMultiEngineAiRequest({ fetchFn = fetch, systemPrompt, userPrompt, history = [], fallbackBuilder }) {
    const settings = loadAiEngineSettings();
    if (settings.mode === 'ollama') {
      return askOllamaChat(fetchFn, settings.ollamaBaseUrl, settings.ollamaModelName, systemPrompt, userPrompt, history);
    }
    if (settings.mode === 'gemini') {
      return askGeminiText(fetchFn, settings.geminiApiKey || loadGeminiPhotoApiKey(), systemPrompt, userPrompt, history);
    }
    return askWebOfflineModel(settings, systemPrompt, userPrompt, history, fallbackBuilder);
  }

  // ==================== Node Test Exports ====================
  const exportedApi = {
    formatearTelefonoWhatsApp,
    generateOrderCode,
    computePaymentMetrics,
    evaluateWarranty,
    extractFrequentClients,
    findClientSuggestions,
    computeMonthlyReport,
    computeCashBalance,
    buildBackupPayload,
    parseBackupPayload,
    buildReceiptWhatsAppMessage,
    buildStatusWhatsAppMessage,
    OWNERSHIP_DECLARATION_LABEL,
    OWNERSHIP_FRP_DISCLAIMER_TEXT,
    GOOGLE_ACCOUNT_RECOVERY_URL,
    FRP_RECOVERY_STEPS,
    buildRecoveryWhatsAppMessage,
    DEFAULT_SUPABASE_URL,
    DEFAULT_TALLER_ID,
    normalizeCloudConfig,
    validateCloudConfig,
    orderSyncId,
    sparePartSyncKey,
    sparePartSyncId,
    cashMovementSyncKey,
    cashMovementSyncId,
    orderToRemoteDto,
    remoteDtoToOrder,
    sparePartToRemoteDto,
    remoteDtoToSparePart,
    cashMovementToRemoteDto,
    remoteDtoToCashMovement,
    buildSupabaseUpsertRequest,
    buildSupabaseFetchRequest,
    mergeRemoteDataIntoLocalState,
    FREE_ACTIVE_ORDERS_LIMIT,
    DEFAULT_WEB_SUPPLIERS,
    countActiveOrders,
    parseLicenseExpiryMillis,
    isLifetimeLicenseType,
    isVipActive,
    hasProAccess,
    getVipStatusSummary,
    canCreateNewOrder,
    isAuthLoggedIn,
    validateLicenseRow,
    pickBestActiveLicense,
    verifyAdminPin,
    generateDeviceUuid,
    getOrCreateDeviceId,
    DEFAULT_VIP_WHATSAPP_NUMBER,
    DEFAULT_VIP_REQUEST_MESSAGE,
    parseFlexiblePattern,
    parseFlexibleLabels,
    parseFlexibleReceptionCheck,
    buildVipPurchaseTargetUrl,
    buildSupplierSearchUrl,
    buildSupabaseAuthRequest,
    buildSupabaseLicenseFetchRequest,
    buildSupabaseUserLicensesFetchRequest,
    buildSupabaseLicenseClaimRequest,
    generateRandomVipCode,
    computeMonthlyLicenseIsoExpiry,
    buildSupabaseLicenseCreatePayload,
    buildSupabaseLicenseCreateRequest,
    buildShareVipCodeMessage,
    buildShareVipCodeWhatsAppUrl,
    APP_VERSION,
    LAST_SEEN_VERSION_STORAGE_KEY,
    GEMINI_PHOTO_API_KEY_STORAGE_KEY,
    GEMINI_PHOTO_MODEL,
    GEMINI_PHOTO_FALLBACK_MODEL,
    GEMINI_FALLBACK_DEFAULT_MODELS,
    buildGeminiListModelsUrl,
    isGeminiVisionGenerateModel,
    selectOrderedGeminiVisionModels,
    buildGeminiPhotoGenerateContentUrls,
    requestGeminiPhotoWithFallback,
    GOOGLE_AI_STUDIO_APIKEY_URL,
    REPORT_CATEGORIES,
    WEB_CHANGELOG,
    FULL_SPOTLIGHT_TOUR_STEPS,
    isNewerVersion,
    shouldShowWhatsNewOnStartup,
    parseReleaseNotesBody,
    buildWhatsNewReport,
    buildProblemReportPayload,
    buildSupabaseReportInsertRequest,
    buildSupabaseReportsFetchRequest,
    buildUrgentReportWhatsAppUrl,
    TUTORIAL_STEPS,
    WORKSHOP_TIPS,
    VIP_TRIAL_DURATION_DAYS,
    VIP_TRIAL_DURATION_MILLIS,
    TARIFARIO_CATEGORIES,
    DEFAULT_TARIFARIO_ITEMS,
    parseTrialState,
    isVipTrialActive,
    getTrialRemainingDays,
    getTrialBannerText,
    buildVipTrialInsertPayload,
    buildSupabaseTrialFetchByDeviceRequest,
    buildSupabaseTrialFetchByUserRequest,
    buildSupabaseTrialCreateRequest,
    tarifarioSyncKey,
    tarifarioSyncId,
    applyTarifarioPercentage,
    applyBulkTarifarioPercentage,
    tarifarioToRemoteDto,
    remoteDtoToTarifarioItem,
    DEFAULT_WEB_TRACKING_BASE_URL,
    CUSTOM_FEE_RATES_STORAGE_KEY,
    PUBLIC_TRACKING_STEPS,
    DEFAULT_PAYMENT_CALCULATOR_PRESETS,
    stripSignatureDataUrlPrefix,
    toSignatureDataUrl,
    buildTrackingUrl,
    buildTrackingLinkWhatsAppMessage,
    mapStatusToPublicProgressStage,
    filterPublicOrderData,
    parseInitialTrackingRoute,
    buildSupabasePublicOrderFetchRequest,
    calculateBudgetWithFees,
    buildBudgetQuoteWhatsAppMessage,
    ENACOM_OFFICIAL_URL,
    SECRET_CODE_BRANDS,
    SECRET_WORKSHOP_CODES,
    filterSecretCodes,
    sanitizeImeiDigits,
    computeImeiLuhnCheckDigit,
    validateImeiLuhn,
    extractImeisFromText,
    MODEL_TECH_BRANDS,
    MODEL_TECH_CATALOG,
    normalizeModelCode,
    searchModelCatalog,
    buildModelRealPhotoSearchUrl,
    GEMINI_MODEL_IDENTIFY_PROMPT,
    parseGeminiModelCandidates,
    loadGeminiPhotoApiKey,
    saveGeminiPhotoApiKey,
    AI_ENGINE_SETTINGS_STORAGE_KEY,
    DEFAULT_OLLAMA_BASE_URL,
    WEB_OFFLINE_MODELS,
    normalizeOllamaBaseUrl,
    loadAiEngineSettings,
    saveAiEngineSettings,
    getAiEngineDisplayBadge,
    buildDiagnosticChatPrompt,
    buildWhatsAppQuotePrompt,
    buildFallbackWhatsAppQuote,
    buildOfflineWorkshopDiagnosticReply,
    fetchOllamaTags,
    askOllamaChat,
    askGeminiText
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = exportedApi;
  }

  // Stop here if running under Node unit tests (no DOM)
  if (typeof document === 'undefined' || typeof window === 'undefined') {
    return;
  }

  // ==================== Browser Application State ====================
  const nowDate = new Date();
  const startOfYear = new Date(nowDate.getFullYear(), 0, 0);
  const dayOfYear = Math.floor((nowDate - startOfYear) / 86400000);
  let tipCollapsedPref = false;
  try {
    tipCollapsedPref = localStorage.getItem('tallerfix_tip_collapsed') === 'true';
  } catch (_e) {
    tipCollapsedPref = false;
  }

  let state = loadState();
  let cloudConfig = loadCloudConfig();
  let authSession = loadAuthSession();
  let vipLicense = loadVipLicense();
  let deviceId = getOrCreateDeviceId();
  testerBetaMode = loadTesterBetaMode();
  vipTrial = loadVipTrial();
  const cloudSyncRuntime = {
    isSyncing: false,
    statusType: 'idle', // 'idle' | 'syncing' | 'success' | 'error'
    statusMessage: cloudConfig.lastSyncMessage || ''
  };
  const accountRuntime = {
    authBusy: false,
    authType: 'idle', // 'idle' | 'success' | 'error'
    authMessage: '',
    licenseBusy: false,
    licenseType: 'idle',
    licenseMessage: '',
    genBusy: false,
    genType: 'idle', // 'idle' | 'success' | 'error'
    genMessage: '',
    generatedCode: '',
    generatedPlanType: '',
    generatedExpiresIso: null,
    reportCategory: REPORT_CATEGORIES[0],
    reportMessageText: '',
    reportBusy: false,
    reportStatusType: 'idle', // 'idle' | 'success' | 'error'
    reportStatusMessage: '',
    lastSubmittedReportInfo: null,
    adminReportsBusy: false,
    adminReportsError: '',
    adminReportsList: []
  };
  const ui = {
    activeTab: 'orders', // 'orders' | 'inventory' | 'reports' | 'guides' | 'settings'
    adminUnlocked: false,
    selectedOrderId: null,
    editingOrderId: null, // null = not editing/creating, 'NEW' = new order, number = editing id
    prefillClient: null,
    dashboardFilter: 'TODAS',
    dashboardSearch: '',
    tipIndex: dayOfYear % WORKSHOP_TIPS.length,
    tipCollapsed: tipCollapsedPref,
    inventorySubTab: 'stock', // 'stock' | 'tarifario' | 'comparator'
    inventorySearch: '',
    tarifarioSearch: '',
    comparatorQuery: '',
    reportsSubTab: 'monthly', // 'monthly' | 'cash'
    reportYear: nowDate.getFullYear(),
    reportMonth: nowDate.getMonth(),
    topRankingScope: 'MONTH', // 'MONTH' | 'ALL_TIME'
    cashFilterMode: 'MES', // 'MES' | 'DIA'
    cashDayInput: toDateInputValue(Date.now()),
    activeGuideId: 'BATTERY',
    guideSearch: '',
    guidesSubTab: 'diagnostics', // 'diagnostics' | 'frp' | 'codes_imei' | 'model_id' | 'ai_assistant'
    aiSubMode: 'chat', // 'chat' | 'whatsapp'
    aiChatDevice: '',
    aiChatIssue: '',
    aiChatPrompt: '',
    aiChatMessages: [],
    aiChatBusy: false,
    aiChatError: '',
    aiWaClient: '',
    aiWaPhone: '',
    aiWaDevice: '',
    aiWaRepair: '',
    aiWaPart: '',
    aiWaPrice: '',
    aiWaDelay: '24 a 48 hs',
    aiWaWarranty: '30',
    aiWaDraft: '',
    aiWaEngineLabel: '',
    aiWaBusy: false,
    aiWaError: '',
    ollamaModels: [],
    ollamaTestStatus: 'idle', // 'idle' | 'testing' | 'ok' | 'error'
    ollamaTestMessage: '',
    codesImeiInnerTab: 'codes', // 'codes' | 'imei'
    secretCodeSearch: '',
    secretCodeBrand: 'ALL',
    imeiCheckInput: '',
    modelIdInnerTab: 'code', // 'code' | 'photo'
    modelIdCodeSearch: '',
    modelIdBrand: 'ALL',
    modelIdPhotoPreviewUrl: '',
    modelIdPhotoBase64: '',
    modelIdAiBusy: false,
    modelIdAiError: '',
    modelIdAiMissingKey: false,
    modelIdAiResults: [],
    frpStepIndex: 0,
    frpCompletedSteps: [],
    frpWhatsappPhone: '',
    frpClientName: '',
    frpDeviceModel: '',
    draftOrder: null,
    trackingQuery: '',
    trackingResult: null,
    trackingBusy: false,
    trackingError: '',
    trackingSearched: false,
    trackingPublicMode: false
  };

  function loadCustomFeeRates() {
    const rates = {};
    DEFAULT_PAYMENT_CALCULATOR_PRESETS.forEach((p) => {
      rates[p.id] = p.defaultFeePercent;
    });
    try {
      const raw = localStorage.getItem(CUSTOM_FEE_RATES_STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && typeof parsed === 'object') {
          DEFAULT_PAYMENT_CALCULATOR_PRESETS.forEach((p) => {
            if (parsed[p.id] != null && Number.isFinite(Number(parsed[p.id]))) {
              rates[p.id] = Math.min(95, Math.max(0, Number(parsed[p.id])));
            }
          });
        }
      }
    } catch (_e) {
      // Ignore storage errors
    }
    return rates;
  }

  function saveCustomFeeRate(presetId, feePercent) {
    const rates = loadCustomFeeRates();
    rates[presetId] = Math.min(95, Math.max(0, Number(feePercent) || 0));
    try {
      localStorage.setItem(CUSTOM_FEE_RATES_STORAGE_KEY, JSON.stringify(rates));
    } catch (_e) {
      // Ignore storage errors
    }
    return rates;
  }

  function resetCustomFeeRates() {
    try {
      localStorage.removeItem(CUSTOM_FEE_RATES_STORAGE_KEY);
    } catch (_e) {
      // Ignore storage errors
    }
    return loadCustomFeeRates();
  }

  function defaultState() {
    return {
      settings: {
        workshopName: 'TallerFix',
        currency: '$'
      },
      orders: [],
      spareParts: [],
      tarifario: DEFAULT_TARIFARIO_ITEMS.map((t) => ({ ...t })),
      workshopTags: DEFAULT_TAGS.map((t) => ({ ...t })),
      cashMovements: [],
      guideProgress: {}
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      return {
        settings: {
          workshopName: (parsed.settings && parsed.settings.workshopName) || 'TallerFix',
          currency: (parsed.settings && parsed.settings.currency) || '$'
        },
        orders: Array.isArray(parsed.orders) ? parsed.orders : [],
        spareParts: Array.isArray(parsed.spareParts) ? parsed.spareParts : [],
        tarifario: Array.isArray(parsed.tarifario)
          ? parsed.tarifario
          : DEFAULT_TARIFARIO_ITEMS.map((t) => ({ ...t })),
        workshopTags:
          Array.isArray(parsed.workshopTags) && parsed.workshopTags.length > 0
            ? parsed.workshopTags
            : DEFAULT_TAGS.map((t) => ({ ...t })),
        cashMovements: Array.isArray(parsed.cashMovements) ? parsed.cashMovements : [],
        guideProgress: parsed.guideProgress && typeof parsed.guideProgress === 'object' ? parsed.guideProgress : {}
      };
    } catch (_e) {
      return defaultState();
    }
  }

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (e) {
      showToast('No se pudo guardar en almacenamiento local: ' + e.message, 'error');
    }
  }

  function loadCloudConfig() {
    try {
      const raw = localStorage.getItem(CLOUD_SYNC_STORAGE_KEY);
      if (!raw) return defaultCloudSyncConfig();
      return normalizeCloudConfig(JSON.parse(raw));
    } catch (_e) {
      return defaultCloudSyncConfig();
    }
  }

  function saveCloudConfig(nextConfig) {
    cloudConfig = normalizeCloudConfig(nextConfig || cloudConfig);
    try {
      localStorage.setItem(CLOUD_SYNC_STORAGE_KEY, JSON.stringify(cloudConfig));
    } catch (_e) {
      // Ignore storage quota errors
    }
  }

  function loadAuthSession() {
    try {
      const raw = localStorage.getItem(AUTH_SESSION_STORAGE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      return isAuthLoggedIn(parsed) ? parsed : null;
    } catch (_e) {
      return null;
    }
  }

  function saveAuthSession(session) {
    authSession = isAuthLoggedIn(session) ? { ...session } : null;
    try {
      if (authSession) localStorage.setItem(AUTH_SESSION_STORAGE_KEY, JSON.stringify(authSession));
      else localStorage.removeItem(AUTH_SESSION_STORAGE_KEY);
    } catch (_e) {
      // Ignore storage errors
    }
  }

  function loadVipLicense() {
    try {
      const raw = localStorage.getItem(VIP_LICENSE_STORAGE_KEY);
      if (!raw) return null;
      return JSON.parse(raw);
    } catch (_e) {
      return null;
    }
  }

  function saveVipLicense(license) {
    vipLicense = license && license.codigo ? { ...license } : null;
    try {
      if (vipLicense) localStorage.setItem(VIP_LICENSE_STORAGE_KEY, JSON.stringify(vipLicense));
      else localStorage.removeItem(VIP_LICENSE_STORAGE_KEY);
    } catch (_e) {
      // Ignore storage errors
    }
  }

  function loadTesterBetaMode() {
    try {
      return localStorage.getItem(TESTER_BETA_STORAGE_KEY) === 'true';
    } catch (_e) {
      return false;
    }
  }

  function saveTesterBetaMode(enabled) {
    testerBetaMode = Boolean(enabled);
    try {
      localStorage.setItem(TESTER_BETA_STORAGE_KEY, testerBetaMode ? 'true' : 'false');
    } catch (_e) {
      // Ignore storage errors
    }
  }

  function loadVipTrial() {
    try {
      const raw = localStorage.getItem(VIP_TRIAL_STORAGE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      return parsed && parsed.hasRecord ? parsed : null;
    } catch (_e) {
      return null;
    }
  }

  function saveVipTrial(trialState) {
    vipTrial = trialState && trialState.hasRecord ? { ...trialState } : null;
    try {
      if (vipTrial) localStorage.setItem(VIP_TRIAL_STORAGE_KEY, JSON.stringify(vipTrial));
      else localStorage.removeItem(VIP_TRIAL_STORAGE_KEY);
    } catch (_e) {
      // Ignore storage errors
    }
  }

  async function ensureOrCheckFreeTrial() {
    if (isVipActive(vipLicense)) return vipTrial;
    if (validateCloudConfig(cloudConfig)) return vipTrial;
    if (typeof navigator !== 'undefined' && navigator.onLine === false) return vipTrial;

    deviceId = getOrCreateDeviceId();
    const uid = isAuthLoggedIn(authSession) ? authSession.userId : '';

    try {
      const byDeviceReq = buildSupabaseTrialFetchByDeviceRequest(cloudConfig, deviceId);
      const byDeviceResp = await fetch(byDeviceReq.url, byDeviceReq.options);
      if (!byDeviceResp.ok) {
        return vipTrial;
      }
      let rows = await byDeviceResp.json();
      let existingRow = Array.isArray(rows) && rows.length > 0 ? rows[0] : null;

      if (!existingRow && uid) {
        const byUserReq = buildSupabaseTrialFetchByUserRequest(cloudConfig, uid);
        const byUserResp = await fetch(byUserReq.url, byUserReq.options);
        if (byUserResp.ok) {
          const userRows = await byUserResp.json();
          if (Array.isArray(userRows) && userRows.length > 0) {
            existingRow = userRows[0];
          }
        }
      }

      if (existingRow) {
        const parsed = parseTrialState(existingRow, Date.now());
        if (parsed) saveVipTrial(parsed);
        return vipTrial;
      }

      const payload = buildVipTrialInsertPayload(deviceId, uid, Date.now());
      const createReq = buildSupabaseTrialCreateRequest(cloudConfig, payload);
      const createResp = await fetch(createReq.url, createReq.options);
      if (createResp.ok) {
        const createdRows = await createResp.json().catch(() => []);
        const row = Array.isArray(createdRows) && createdRows.length > 0 ? createdRows[0] : payload;
        const parsed = parseTrialState(row, Date.now());
        if (parsed) saveVipTrial(parsed);
      } else if (createResp.status === 409) {
        const reFetch = await fetch(byDeviceReq.url, byDeviceReq.options);
        if (reFetch.ok) {
          const retryRows = await reFetch.json();
          if (Array.isArray(retryRows) && retryRows.length > 0) {
            const parsed = parseTrialState(retryRows[0], Date.now());
            if (parsed) saveVipTrial(parsed);
          }
        }
      }
    } catch (_e) {
      // Preserve local vipTrial offline without resetting
    }
    return vipTrial;
  }

  async function parseSupabaseErrorResponse(resp, table) {
    let detail = '';
    try {
      const text = await resp.text();
      if (text) {
        try {
          const j = JSON.parse(text);
          detail = j.message || j.msg || j.error_description || j.error || j.hint || text.slice(0, 140);
        } catch (_parseErr) {
          detail = text.slice(0, 140);
        }
      }
    } catch (_e) {
      detail = '';
    }
    if (!detail) {
      if (resp.status === 401 || resp.status === 403) {
        detail = `Anon Key inválida o políticas RLS bloqueando '${table}'`;
      } else if (resp.status === 404) {
        detail = `Tabla '${table}' no encontrada en Supabase`;
      } else {
        detail = 'Error de servidor';
      }
    }
    return `Error HTTP ${resp.status} (${table}): ${detail}`;
  }

  async function upsertRowsToSupabase(table, rows) {
    if (!rows || !rows.length) return { ok: true };
    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) return { ok: false, error: validationErr };
    const req = buildSupabaseUpsertRequest(cloudConfig, table, rows);
    try {
      let resp = await fetch(req.url, req.options);
      if (!resp.ok && resp.status === 400 && rows.some((r) => r && (r.user_id || r.firma_base64 !== undefined))) {
        const sanitizedRows = rows.map((r) => {
          const copy = { ...r };
          delete copy.user_id;
          delete copy.firma_base64;
          return copy;
        });
        const retryReq = buildSupabaseUpsertRequest(cloudConfig, table, sanitizedRows);
        resp = await fetch(retryReq.url, retryReq.options);
      }
      if (!resp.ok) {
        return { ok: false, error: await parseSupabaseErrorResponse(resp, table) };
      }
      return { ok: true };
    } catch (err) {
      return { ok: false, error: `Sin conexión al subir ${table}: ${(err && err.message) || 'error de red'}` };
    }
  }

  async function fetchRowsFromSupabase(table) {
    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) return { ok: false, error: validationErr };
    const uid = isAuthLoggedIn(authSession) ? authSession.userId : '';
    const req = buildSupabaseFetchRequest(cloudConfig, table, uid);
    try {
      let resp = await fetch(req.url, req.options);
      if (!resp.ok && resp.status === 400 && uid) {
        const fallbackReq = buildSupabaseFetchRequest(cloudConfig, table, '');
        resp = await fetch(fallbackReq.url, fallbackReq.options);
      }
      if (!resp.ok) {
        return { ok: false, error: await parseSupabaseErrorResponse(resp, table) };
      }
      const data = await resp.json();
      return { ok: true, data: Array.isArray(data) ? data : [] };
    } catch (err) {
      return { ok: false, error: `Sin conexión al consultar ${table}: ${(err && err.message) || 'error de red'}` };
    }
  }

  function enqueueAndPushSync(table, dto) {
    if (!hasProAccess(vipLicense)) return;
    if (validateCloudConfig(cloudConfig)) return;
    if (!cloudConfig.pending || typeof cloudConfig.pending !== 'object') {
      cloudConfig.pending = { ordenes: {}, repuestos: {}, caja_movimientos: {}, tarifario: {} };
    }
    if (!cloudConfig.pending[table]) cloudConfig.pending[table] = {};
    cloudConfig.pending[table][dto.id] = dto;
    saveCloudConfig();
    if (typeof navigator !== 'undefined' && navigator.onLine === false) return;
    upsertRowsToSupabase(table, [dto]).then((res) => {
      if (res.ok && cloudConfig.pending[table]) {
        delete cloudConfig.pending[table][dto.id];
        saveCloudConfig();
      }
    });
  }

  function scheduleOrderSync(order, eliminado) {
    if (!order || !order.orderCode) return;
    const uid = isAuthLoggedIn(authSession) ? authSession.userId : '';
    const dto = orderToRemoteDto(
      order,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : order.updatedAtMillis,
      uid
    );
    enqueueAndPushSync('ordenes', dto);
  }

  function scheduleSparePartSync(part, eliminado) {
    if (!part || !part.name) return;
    const uid = isAuthLoggedIn(authSession) ? authSession.userId : '';
    const dto = sparePartToRemoteDto(
      part,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : part.updatedAtMillis,
      uid
    );
    enqueueAndPushSync('repuestos', dto);
  }

  function scheduleCashMovementSync(movement, eliminado) {
    if (!movement || !movement.description) return;
    const uid = isAuthLoggedIn(authSession) ? authSession.userId : '';
    const dto = cashMovementToRemoteDto(
      movement,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : movement.timestampMillis,
      uid
    );
    enqueueAndPushSync('caja_movimientos', dto);
  }

  function scheduleTarifarioSync(item, eliminado) {
    if (!item || !item.name) return;
    const uid = isAuthLoggedIn(authSession) ? authSession.userId : '';
    const dto = tarifarioToRemoteDto(
      item,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : item.updatedAtMillis,
      uid
    );
    enqueueAndPushSync('tarifario', dto);
  }

  async function restoreVipFromSupabaseForSession(session) {
    if (!isAuthLoggedIn(session)) return null;
    if (validateCloudConfig(cloudConfig)) return null;
    deviceId = getOrCreateDeviceId();
    const req = buildSupabaseUserLicensesFetchRequest(cloudConfig, session.userId);
    try {
      const resp = await fetch(req.url, req.options);
      if (!resp.ok) return null;
      const rows = await resp.json();
      const best = pickBestActiveLicense(rows, session.userId, Date.now(), deviceId);
      if (best) {
        const matchingRow = (Array.isArray(rows) ? rows : []).find(
          (r) => String(r && r.codigo ? r.codigo : '').trim().toUpperCase() === best.codigo
        );
        const existingDevice = String(
          matchingRow && (matchingRow.device_id != null ? matchingRow.device_id : matchingRow.deviceId || '')
        ).trim();
        if (!existingDevice) {
          const claimReq = buildSupabaseLicenseClaimRequest(cloudConfig, best.codigo, session.userId, deviceId);
          await fetch(claimReq.url, claimReq.options).catch(() => null);
        }
        saveVipLicense(best);
        return best;
      }
      return null;
    } catch (_e) {
      return null;
    }
  }

  async function syncWithSupabase(opts) {
    const manual = Boolean(opts && opts.manual);
    const requireVip = opts && opts.requireVip !== undefined ? Boolean(opts.requireVip) : true;
    if (cloudSyncRuntime.isSyncing) return false;

    if (requireVip && !hasProAccess(vipLicense)) {
      if (manual) {
        openAccountVipModal('vip', 'Sincronización automática en la nube con Supabase');
      }
      return false;
    }

    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) {
      cloudSyncRuntime.statusType = 'error';
      cloudSyncRuntime.statusMessage = validationErr;
      if (manual) {
        showToast(validationErr, 'error');
        if (ui.activeTab === 'settings') render();
      }
      return false;
    }

    cloudSyncRuntime.isSyncing = true;
    cloudSyncRuntime.statusType = 'syncing';
    cloudSyncRuntime.statusMessage = 'Sincronizando con Supabase...';
    if (manual && ui.activeTab === 'settings') render();

    try {
      const coreTables = ['ordenes', 'repuestos', 'caja_movimientos'];
      for (const table of coreTables) {
        const queuedObj = (cloudConfig.pending && cloudConfig.pending[table]) || {};
        const rows = Object.values(queuedObj);
        if (rows.length > 0) {
          const pushRes = await upsertRowsToSupabase(table, rows);
          if (!pushRes.ok) {
            throw new Error(pushRes.error);
          }
          cloudConfig.pending[table] = {};
          saveCloudConfig();
        }
      }
      const queuedTarifario = Object.values((cloudConfig.pending && cloudConfig.pending.tarifario) || {});
      if (queuedTarifario.length > 0) {
        const pushTarRes = await upsertRowsToSupabase('tarifario', queuedTarifario);
        if (pushTarRes.ok) {
          cloudConfig.pending.tarifario = {};
          saveCloudConfig();
        }
      }

      const [ordersRes, partsRes, movsRes, tarifarioRes] = await Promise.all([
        fetchRowsFromSupabase('ordenes'),
        fetchRowsFromSupabase('repuestos'),
        fetchRowsFromSupabase('caja_movimientos'),
        fetchRowsFromSupabase('tarifario')
      ]);
      if (!ordersRes.ok) throw new Error(ordersRes.error);
      if (!partsRes.ok) throw new Error(partsRes.error);
      if (!movsRes.ok) throw new Error(movsRes.error);

      const tarifarioAvailable = tarifarioRes.ok;
      const currentUid = isAuthLoggedIn(authSession) ? authSession.userId : '';
      const merged = mergeRemoteDataIntoLocalState(
        { ...state, userId: currentUid },
        {
          ordenes: ordersRes.data,
          repuestos: partsRes.data,
          caja_movimientos: movsRes.data,
          tarifario: tarifarioAvailable ? tarifarioRes.data : []
        },
        cloudConfig.tallerId
      );

      state.orders = merged.orders;
      state.spareParts = merged.spareParts;
      state.cashMovements = merged.cashMovements;
      if (tarifarioAvailable) {
        state.tarifario = merged.tarifario;
      }
      saveState();

      for (const table of coreTables) {
        const upRows = merged.toPushUp[table] || [];
        if (upRows.length > 0) {
          const resUp = await upsertRowsToSupabase(table, upRows);
          if (!resUp.ok) throw new Error(resUp.error);
        }
      }
      if (tarifarioAvailable && merged.toPushUp.tarifario && merged.toPushUp.tarifario.length > 0) {
        await upsertRowsToSupabase('tarifario', merged.toPushUp.tarifario);
      }

      const now = Date.now();
      cloudConfig.lastSyncMillis = now;
      cloudConfig.lastSyncMessage = 'Conectado y sincronizado ✓';
      saveCloudConfig();
      cloudSyncRuntime.statusType = 'success';
      cloudSyncRuntime.statusMessage = 'Conectado y sincronizado ✓';
      if (manual) showToast('Conectado y sincronizado ✓', 'success');
      return true;
    } catch (err) {
      const msg = (err && err.message) || 'No se pudo sincronizar con Supabase.';
      cloudSyncRuntime.statusType = 'error';
      cloudSyncRuntime.statusMessage = msg;
      cloudConfig.lastSyncMessage = msg;
      saveCloudConfig();
      if (manual) showToast(msg, 'error');
      return false;
    } finally {
      cloudSyncRuntime.isSyncing = false;
      render();
    }
  }

  async function performSupabaseAuth(mode, email, password) {
    const cleanEmail = String(email || '').trim();
    const cleanPassword = String(password || '');
    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) return { ok: false, error: validationErr };
    if (!cleanEmail || !cleanEmail.includes('@')) {
      return { ok: false, error: 'Ingresa un correo electrónico válido.' };
    }
    if (cleanPassword.length < 6) {
      return { ok: false, error: 'La contraseña debe tener al menos 6 caracteres.' };
    }
    const req = buildSupabaseAuthRequest(cloudConfig, mode, cleanEmail, cleanPassword);
    try {
      const resp = await fetch(req.url, req.options);
      if (!resp.ok) {
        return { ok: false, error: await parseSupabaseErrorResponse(resp, 'auth') };
      }
      const data = await resp.json();
      const accessToken = data.access_token || '';
      const refreshToken = data.refresh_token || '';
      const userObj = data.user || data;
      const userId = (userObj && userObj.id) || data.id || '';
      const userEmail = (userObj && userObj.email) || cleanEmail;

      if (!accessToken || !userId) {
        return {
          ok: true,
          needsConfirmation: true,
          message: 'Cuenta creada ✓. Si Supabase solicita confirmar tu correo, revísalo e inicia sesión.'
        };
      }

      const nextSession = {
        accessToken,
        refreshToken,
        userId,
        email: userEmail,
        loggedInAtMillis: Date.now()
      };
      saveAuthSession(nextSession);

      // Restore linked VIP license, check anti-reset 15d trial if unpaid, and recover cloud data
      const restoredVip = await restoreVipFromSupabaseForSession(nextSession);
      if (!restoredVip) {
        await ensureOrCheckFreeTrial();
      }
      const synced = await syncWithSupabase({ manual: false, requireVip: false });
      const vipLabel = restoredVip
        ? ' · Licencia VIP restaurada ✓'
        : isVipTrialActive(vipTrial)
          ? ` · ${getTrialBannerText(vipTrial)}`
          : '';
      const syncLabel = synced ? ' · Datos recuperados ✓' : '';
      return {
        ok: true,
        needsConfirmation: false,
        restoredVip,
        message: `Sesión iniciada como ${userEmail}${vipLabel}${syncLabel}`
      };
    } catch (err) {
      return { ok: false, error: `Sin conexión al autenticar: ${(err && err.message) || 'error de red'}` };
    }
  }

  async function activateVipLicenseByCode(rawCode) {
    const cleanCode = String(rawCode || '').trim().toUpperCase();
    if (!cleanCode) {
      return { ok: false, error: 'Ingresa tu Código de Activación (ej. TALLER-VIP-2026).' };
    }
    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) return { ok: false, error: validationErr };
    if (!isAuthLoggedIn(authSession)) {
      return { ok: false, error: 'Inicia sesión primero en "Mi Cuenta TallerFix" para vincular tu licencia.' };
    }

    deviceId = getOrCreateDeviceId();
    const fetchReq = buildSupabaseLicenseFetchRequest(cloudConfig, cleanCode);
    try {
      const fetchResp = await fetch(fetchReq.url, fetchReq.options);
      if (!fetchResp.ok) {
        return { ok: false, error: await parseSupabaseErrorResponse(fetchResp, 'licencias') };
      }
      const rows = await fetchResp.json();
      const firstRow = Array.isArray(rows) && rows.length > 0 ? rows[0] : null;
      if (!firstRow) {
        return { ok: false, error: `No se encontró el código "${cleanCode}".` };
      }
      const check = validateLicenseRow(firstRow, authSession.userId, Date.now(), deviceId);
      if (!check.valid) {
        return { ok: false, error: check.reason };
      }

      const existingAssignedUid = String(firstRow.user_id != null ? firstRow.user_id : firstRow.userId || '').trim();
      const existingAssignedDevice = String(firstRow.device_id != null ? firstRow.device_id : firstRow.deviceId || '').trim();
      if (existingAssignedUid !== authSession.userId || existingAssignedDevice !== deviceId) {
        const claimReq = buildSupabaseLicenseClaimRequest(cloudConfig, cleanCode, authSession.userId, deviceId);
        const claimResp = await fetch(claimReq.url, claimReq.options);
        if (!claimResp.ok) {
          return { ok: false, error: await parseSupabaseErrorResponse(claimResp, 'licencias') };
        }
      }

      saveVipLicense(check.license);
      const summary = getVipStatusSummary(check.license, countActiveOrders(state.orders), Date.now(), testerBetaMode);
      return {
        ok: true,
        license: check.license,
        message: `¡${summary.headline} (${summary.detail})!`
      };
    } catch (err) {
      return { ok: false, error: `Sin conexión al validar licencia: ${(err && err.message) || 'error de red'}` };
    }
  }

  function openAccountVipModal(initialTab, lockedFeatureLabel) {
    let activeModalTab = initialTab === 'account' ? 'account' : 'vip';
    let authMode = 'login'; // 'login' | 'signup'

    function buildModalHtml() {
      const vipActive = hasProAccess(vipLicense);
      const loggedIn = isAuthLoggedIn(authSession);
      const activeCount = countActiveOrders(state.orders);
      const vipSummary = getVipStatusSummary(vipLicense, activeCount, Date.now(), testerBetaMode);
      const needsCloudConfig = Boolean(validateCloudConfig(cloudConfig));

      return `
        <div class="stack">
          ${
            lockedFeatureLabel
              ? `<div class="frp-alert-24h" style="display:flex;align-items:center;gap:8px;justify-content:space-between;">
                   <span>👑 Función PRO: <strong>${escapeHtml(lockedFeatureLabel)}</strong></span>
                   <span class="badge-pro">PRO</span>
                 </div>`
              : ''
          }

          <div class="segmented" style="width:100%;display:grid;grid-template-columns:1fr 1fr;">
            <button type="button" class="segmented-btn ${activeModalTab === 'vip' ? 'active' : ''}" data-acc-tab="vip">👑 TallerFix PRO / VIP</button>
            <button type="button" class="segmented-btn ${activeModalTab === 'account' ? 'active' : ''}" data-acc-tab="account">👤 Mi Cuenta ${loggedIn ? '✓' : ''}</button>
          </div>

          ${
            needsCloudConfig
              ? `<div class="card-subtle muted" style="font-size:0.84rem;">
                   ℹ️ Conexión en la nube pendiente de configuración por el administrador (Ajustes → Acceso Administrador).
                 </div>`
              : ''
          }

          ${
            activeModalTab === 'vip'
              ? `
            <div class="${vipActive ? 'vip-active-card' : 'card-subtle'} stack">
              <div class="card-header-row">
                <div>
                  <div class="meta-item-label">Estado de tu suscripción</div>
                  <div style="font-size:1.12rem;font-weight:900;color:${vipActive ? '#065F46' : 'var(--ink)'};">${escapeHtml(vipSummary.headline)}</div>
                  <div class="muted" style="color:${vipActive ? '#047857' : 'var(--ink-muted)'};">${escapeHtml(vipSummary.detail)}</div>
                </div>
                <span class="badge ${vipActive ? 'badge-listo' : 'badge-pro'}">${vipActive ? 'VIP ACTIVO' : 'FREE'}</span>
              </div>
              ${vipActive && vipLicense && vipLicense.codigo ? `<div class="muted mono">Código: ${escapeHtml(vipLicense.codigo)}</div>` : ''}
            </div>

            ${
              !isVipActive(vipLicense) && isVipTrialActive(vipTrial)
                ? `<div class="trial-active-banner" id="vip-modal-trial-banner">
                     🎁 <span>${escapeHtml(getTrialBannerText(vipTrial))}</span>
                   </div>`
                : !isVipActive(vipLicense) && vipTrial && vipTrial.hasRecord
                  ? `<div class="trial-expired-banner" id="vip-modal-trial-expired-banner">
                       ⏳ <span>Tu prueba gratuita de 15 días finalizó. Activa una licencia para mantener TallerFix PRO.</span>
                     </div>`
                  : ''
            }

            <div class="card-subtle stack" style="gap:6px;text-align:left;">
              <div class="form-label">¿Qué desbloquea TallerFix PRO / VIP?</div>
              <div style="font-size:0.86rem;">✓ Órdenes activas ilimitadas (Plan Gratuito: hasta 15)</div>
              <div style="font-size:0.86rem;">✓ Reportes Mensuales, Rankings y exportación PDF</div>
              <div style="font-size:0.86rem;">✓ Control de Caja, Ingresos Extra y Gastos</div>
              <div style="font-size:0.86rem;">✓ Comparador Web de Repuestos y Tarifario en la Nube</div>
              <div style="font-size:0.86rem;">✓ Sincronización automática multi-dispositivo en Supabase</div>
            </div>

            ${
              !loggedIn
                ? `<div class="sync-feedback sync-feedback-err" style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap;">
                     <span>Inicia sesión en <strong>Mi Cuenta TallerFix</strong> para vincular tu licencia.</span>
                     <button type="button" class="btn btn-primary btn-compact" id="vip-go-login-btn">Ir a Mi Cuenta →</button>
                   </div>`
                : ''
            }

            <form id="vip-activate-form" class="stack">
              <div class="form-group">
                <label class="form-label" for="vip-code-input">Código de Activación</label>
                <input id="vip-code-input" class="input mono" placeholder="Ej. TALLER-VIP-2026" style="text-transform:uppercase;" />
              </div>
              <button type="submit" class="btn btn-vip-gold btn-full" id="vip-activate-submit-btn" ${accountRuntime.licenseBusy ? 'disabled' : ''}>
                ${accountRuntime.licenseBusy ? '⏳ Validando licencia...' : '👑 Activar Licencia'}
              </button>
            </form>

            ${
              accountRuntime.licenseMessage
                ? `<div class="sync-feedback ${accountRuntime.licenseType === 'success' ? 'sync-feedback-ok' : accountRuntime.licenseType === 'error' ? 'sync-feedback-err' : ''}">${escapeHtml(accountRuntime.licenseMessage)}</div>`
                : ''
            }

            <a href="${escapeHtml(buildVipPurchaseTargetUrl(cloudConfig.vipPurchaseUrl))}" target="_blank" rel="noopener noreferrer" class="btn btn-whatsapp btn-full" id="vip-obtain-btn">
              💬 Obtener Licencia VIP (Mensual o De Por Vida)
            </a>
          `
              : `
            <div class="card-subtle stack">
              <div style="font-weight:800;">Mi Cuenta TallerFix (Respaldo en la Nube)</div>
              <div class="muted">Recupera automáticamente tus órdenes, repuestos, movimientos de caja y licencia VIP al reinstalar o cambiar de teléfono.</div>
            </div>

            ${
              loggedIn
                ? `
              <div class="card-subtle stack">
                <div class="card-header-row">
                  <div>
                    <div class="meta-item-label">Cuenta conectada</div>
                    <div style="font-weight:800;">${escapeHtml(authSession.email)}</div>
                    <div class="muted mono" style="font-size:0.75rem;">ID: ${escapeHtml(authSession.userId)}</div>
                  </div>
                  <span class="badge badge-listo">Sesión activa</span>
                </div>
                <div class="grid-2">
                  <button type="button" class="btn btn-primary" id="acc-recover-now-btn" ${accountRuntime.authBusy ? 'disabled' : ''}>☁️ Recuperar / Sincronizar</button>
                  <button type="button" class="btn btn-outline-danger" id="acc-logout-btn">Cerrar sesión</button>
                </div>
              </div>
            `
                : `
              <div class="segmented" style="width:100%;display:grid;grid-template-columns:1fr 1fr;">
                <button type="button" class="segmented-btn ${authMode === 'login' ? 'active' : ''}" data-auth-mode="login">Iniciar sesión</button>
                <button type="button" class="segmented-btn ${authMode === 'signup' ? 'active' : ''}" data-auth-mode="signup">Crear cuenta</button>
              </div>
              <form id="auth-submit-form" class="stack">
                <div class="form-group">
                  <label class="form-label" for="auth-email-input">Correo electrónico</label>
                  <input id="auth-email-input" class="input" type="email" required placeholder="tu@taller.com" />
                </div>
                <div class="form-group">
                  <label class="form-label" for="auth-pass-input">Contraseña</label>
                  <input id="auth-pass-input" class="input" type="password" minlength="6" required placeholder="Mínimo 6 caracteres" />
                </div>
                <button type="submit" class="btn btn-primary btn-full" id="auth-submit-btn" ${accountRuntime.authBusy ? 'disabled' : ''}>
                  ${accountRuntime.authBusy ? '⏳ Conectando...' : authMode === 'signup' ? 'Crear cuenta y respaldar' : 'Iniciar sesión y recuperar datos'}
                </button>
              </form>
            `
            }

            ${
              accountRuntime.authMessage
                ? `<div class="sync-feedback ${accountRuntime.authType === 'success' ? 'sync-feedback-ok' : accountRuntime.authType === 'error' ? 'sync-feedback-err' : ''}">${escapeHtml(accountRuntime.authMessage)}</div>`
                : ''
            }
          `
          }
        </div>
      `;
    }

    function mountModalEvents() {
      const body = document.getElementById('modal-body');
      if (!body) return;

      body.querySelectorAll('[data-acc-tab]').forEach((btn) => {
        btn.addEventListener('click', () => {
          activeModalTab = btn.getAttribute('data-acc-tab');
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      });

      const goLoginBtn = document.getElementById('vip-go-login-btn');
      if (goLoginBtn) {
        goLoginBtn.addEventListener('click', () => {
          activeModalTab = 'account';
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      }

      body.querySelectorAll('[data-auth-mode]').forEach((btn) => {
        btn.addEventListener('click', () => {
          authMode = btn.getAttribute('data-auth-mode');
          accountRuntime.authMessage = '';
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      });

      const authForm = document.getElementById('auth-submit-form');
      if (authForm) {
        authForm.addEventListener('submit', async (e) => {
          e.preventDefault();
          const emailVal = document.getElementById('auth-email-input').value;
          const passVal = document.getElementById('auth-pass-input').value;
          accountRuntime.authBusy = true;
          accountRuntime.authType = 'idle';
          accountRuntime.authMessage = 'Autenticando y recuperando respaldo...';
          body.innerHTML = buildModalHtml();
          mountModalEvents();

          const res = await performSupabaseAuth(authMode, emailVal, passVal);
          accountRuntime.authBusy = false;
          accountRuntime.authType = res.ok ? 'success' : 'error';
          accountRuntime.authMessage = res.ok ? res.message : res.error;
          if (res.ok) showToast(res.message, 'success');
          render();
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      }

      const recoverNowBtn = document.getElementById('acc-recover-now-btn');
      if (recoverNowBtn) {
        recoverNowBtn.addEventListener('click', async () => {
          accountRuntime.authBusy = true;
          accountRuntime.authType = 'idle';
          accountRuntime.authMessage = 'Buscando licencia VIP y respaldo en Supabase...';
          body.innerHTML = buildModalHtml();
          mountModalEvents();

          const restored = await restoreVipFromSupabaseForSession(authSession);
          const synced = await syncWithSupabase({ manual: false, requireVip: false });
          accountRuntime.authBusy = false;
          accountRuntime.authType = synced ? 'success' : 'error';
          accountRuntime.authMessage = synced
            ? `Respaldo recuperado ✓${restored ? ' · Licencia VIP activa ✓' : ''}`
            : cloudSyncRuntime.statusMessage || 'No se pudo descargar el respaldo.';
          render();
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      }

      const logoutBtn = document.getElementById('acc-logout-btn');
      if (logoutBtn) {
        logoutBtn.addEventListener('click', () => {
          saveAuthSession(null);
          saveVipLicense(null);
          accountRuntime.authMessage = 'Sesión cerrada.';
          accountRuntime.authType = 'idle';
          accountRuntime.licenseMessage = '';
          render();
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      }

      const vipForm = document.getElementById('vip-activate-form');
      if (vipForm) {
        vipForm.addEventListener('submit', async (e) => {
          e.preventDefault();
          const codeVal = document.getElementById('vip-code-input').value;
          accountRuntime.licenseBusy = true;
          accountRuntime.licenseType = 'idle';
          accountRuntime.licenseMessage = 'Verificando código en Supabase...';
          body.innerHTML = buildModalHtml();
          mountModalEvents();

          const res = await activateVipLicenseByCode(codeVal);
          accountRuntime.licenseBusy = false;
          accountRuntime.licenseType = res.ok ? 'success' : 'error';
          accountRuntime.licenseMessage = res.ok ? res.message : res.error;
          if (res.ok) showToast(res.message, 'success');
          render();
          body.innerHTML = buildModalHtml();
          mountModalEvents();
        });
      }
    }

    openModal('Cuenta y TallerFix PRO / VIP', buildModalHtml(), mountModalEvents);
  }

  function showToast(message, variant) {
    const rootEl = document.getElementById('toast-root');
    if (!rootEl) return;
    const el = document.createElement('div');
    el.className = 'toast' + (variant === 'error' ? ' toast-error' : variant === 'success' ? ' toast-success' : '');
    el.textContent = message;
    rootEl.appendChild(el);
    setTimeout(() => {
      el.remove();
    }, 3200);
  }

  let modalCleanupFn = null;

  function setModalCleanup(fn) {
    modalCleanupFn = typeof fn === 'function' ? fn : null;
  }

  function runModalCleanup() {
    if (typeof modalCleanupFn === 'function') {
      try {
        modalCleanupFn();
      } catch (_e) {
        // Ignore cleanup errors
      }
    }
    modalCleanupFn = null;
  }

  function openModal(title, htmlContent, onMount) {
    runModalCleanup();
    const backdrop = document.getElementById('modal-root');
    document.getElementById('modal-title').textContent = title;
    const body = document.getElementById('modal-body');
    body.innerHTML = htmlContent;
    backdrop.classList.remove('hidden');
    if (typeof onMount === 'function') onMount(body);
  }

  function closeModal() {
    runModalCleanup();
    const backdrop = document.getElementById('modal-root');
    backdrop.classList.add('hidden');
    document.getElementById('modal-body').innerHTML = '';
  }

  function openWhatsApp(rawPhone, message) {
    const formatted = formatearTelefonoWhatsApp(rawPhone);
    if (!formatted) {
      showToast('El número de teléfono del cliente no es válido.', 'error');
      return;
    }
    const url = `https://api.whatsapp.com/send?phone=${formatted}&text=${encodeURIComponent(message)}`;
    window.open(url, '_blank', 'noopener,noreferrer');
  }

  // ==================== Navigation Rendering ====================
  const NAV_ITEMS = [
    { id: 'orders', label: 'Órdenes', icon: '📋', pro: false },
    { id: 'inventory', label: 'Inventario', icon: '📦', pro: false },
    { id: 'reports', label: 'Reportes', icon: '📊', pro: true },
    { id: 'cashShortcut', label: 'Caja', icon: '💵', pro: true },
    { id: 'guides', label: 'Guías', icon: '💡', pro: false },
    { id: 'settings', label: 'Ajustes', icon: '⚙️', pro: false }
  ];

  function isNavActive(itemId) {
    if (itemId === 'cashShortcut') return ui.activeTab === 'reports' && ui.reportsSubTab === 'cash';
    if (itemId === 'reports') return ui.activeTab === 'reports' && ui.reportsSubTab === 'monthly';
    return ui.activeTab === itemId;
  }

  function switchNav(itemId) {
    ui.selectedOrderId = null;
    ui.editingOrderId = null;
    ui.draftOrder = null;
    if (itemId !== 'settings') {
      ui.adminUnlocked = false;
    }
    if (itemId === 'cashShortcut') {
      ui.activeTab = 'reports';
      ui.reportsSubTab = 'cash';
    } else if (itemId === 'reports') {
      ui.activeTab = 'reports';
      ui.reportsSubTab = 'monthly';
    } else {
      ui.activeTab = itemId;
    }
    render();
  }

  function renderNav() {
    const sidebar = document.getElementById('sidebar-nav');
    const bottom = document.getElementById('bottom-nav');
    const showProBadges = !hasProAccess(vipLicense);

    sidebar.innerHTML =
      NAV_ITEMS.map(
        (item) => `
      <button type="button" class="sidebar-nav-btn ${isNavActive(item.id) ? 'active' : ''}" data-nav="${item.id}">
        <span>${item.icon}</span>
        <span>${item.label}</span>
        ${item.pro && showProBadges ? '<span class="nav-pro-tag">PRO</span>' : ''}
      </button>
    `
      ).join('') +
      `<button type="button" class="sidebar-nav-btn ${ui.activeTab === 'tracking' ? 'active' : ''}" data-nav="tracking">
         <span>🔍</span>
         <span>Consultar mi Reparación</span>
       </button>`;

    bottom.innerHTML = NAV_ITEMS.map(
      (item) => `
      <button type="button" class="bottom-nav-btn ${isNavActive(item.id) ? 'active' : ''}" data-nav="${item.id}">
        ${item.pro && showProBadges ? '<span class="nav-pro-tag-mini">PRO</span>' : ''}
        <span class="bottom-nav-icon">${item.icon}</span>
        <span>${item.label}</span>
      </button>
    `
    ).join('');

    document.querySelectorAll('[data-nav]').forEach((btn) => {
      btn.addEventListener('click', () => switchNav(btn.getAttribute('data-nav')));
    });

    const canNew = canCreateNewOrder(state.orders, vipLicense, Date.now(), testerBetaMode);
    const deskNewBtn = document.getElementById('desktop-new-order-btn');
    if (deskNewBtn) {
      deskNewBtn.innerHTML = canNew ? '+ Nueva Orden' : '+ Nueva Orden <span class="badge-pro" style="margin-left:6px;">PRO</span>';
    }
    const mobNewBtn = document.getElementById('mobile-new-order-btn');
    if (mobNewBtn) {
      mobNewBtn.textContent = canNew ? '+ Nueva' : '+ Nueva · PRO';
    }
  }

  function updateTopBar() {
    const titleEl = document.getElementById('topbar-title');
    const subEl = document.getElementById('topbar-subtitle');
    const accountBtn = document.getElementById('topbar-account-vip-btn');
    const trackBtn = document.getElementById('topbar-track-order-btn');
    const workshop = state.settings.workshopName || 'TallerFix';
    const vip = hasProAccess(vipLicense);
    const loggedIn = isAuthLoggedIn(authSession);

    if (accountBtn) {
      accountBtn.classList.toggle('is-vip', vip);
      accountBtn.textContent = vip ? '👑 VIP ✓' : loggedIn ? '👤 Cuenta · PRO' : '👤 Mi Cuenta';
    }
    if (trackBtn) {
      trackBtn.classList.toggle('is-active', ui.activeTab === 'tracking' && ui.editingOrderId === null && ui.selectedOrderId === null);
    }

    if (ui.editingOrderId !== null) {
      titleEl.textContent = ui.editingOrderId === 'NEW' ? 'Nueva Orden' : 'Editar Orden';
      subEl.textContent = workshop + ' — Recepción y datos';
      return;
    }
    if (ui.selectedOrderId !== null) {
      const ord = state.orders.find((o) => o.id === ui.selectedOrderId);
      titleEl.textContent = ord ? `Orden ${ord.orderCode}` : 'Detalle de Orden';
      subEl.textContent = ord ? `${ord.clientName} · ${ord.deviceModel}` : workshop;
      return;
    }

    const titles = {
      orders: [workshop, 'Órdenes de reparación y entregas'],
      inventory: [
        'Inventario y Precios',
        ui.inventorySubTab === 'tarifario'
          ? 'Tarifario / Lista de precios de reparaciones'
          : ui.inventorySubTab === 'comparator'
            ? 'Comparador web de repuestos'
            : 'Stock de repuestos y costo unitario'
      ],
      reports: [
        ui.reportsSubTab === 'cash' ? 'Caja y Gastos' : 'Reportes Mensuales',
        ui.reportsSubTab === 'cash' ? 'Ingresos extra, gastos y saldo real' : 'Facturación, ganancia neta y Top 5'
      ],
      guides: ['Asistente Técnico', '16 guías offline y Tests de Hardware'],
      settings: ['Ajustes y Respaldo', 'Cuenta, VIP, tutorial y respaldo .json'],
      tracking: ['Consultar mi Reparación', 'Seguimiento público en tiempo real (Modo Mostrador)']
    };
    const [t, s] = titles[ui.activeTab] || [workshop, 'Panel del taller'];
    titleEl.textContent = t;
    subEl.textContent = s;
  }

  // ==================== Pattern Lock Widget ====================
  function patternCoords(index, size) {
    const pad = size * 0.2;
    const step = (size - pad * 2) / 2;
    const row = Math.floor(index / 3);
    const col = index % 3;
    return { x: pad + col * step, y: pad + row * step };
  }

  function renderPatternHtml(selectedIndices, idPrefix, readOnly) {
    const size = 220;
    const seq = Array.isArray(selectedIndices) ? selectedIndices : [];
    const points = seq.map((idx) => patternCoords(idx, size));
    let linesSvg = '';
    for (let i = 0; i < points.length - 1; i++) {
      linesSvg += `<line x1="${points[i].x}" y1="${points[i].y}" x2="${points[i + 1].x}" y2="${points[i + 1].y}" stroke="#1D4ED8" stroke-width="5" stroke-linecap="round" />`;
    }
    const nodesHtml = Array.from({ length: 9 }, (_, i) => {
      const pos = patternCoords(i, size);
      const orderPos = seq.indexOf(i);
      const selected = orderPos !== -1;
      return `<div class="pattern-node ${selected ? 'selected' : ''}" style="left:${pos.x}px;top:${pos.y}px">${selected ? orderPos + 1 : i + 1}</div>`;
    }).join('');

    return `
      <div class="pattern-wrapper">
        <div id="${idPrefix}-pad" class="pattern-pad" ${readOnly ? 'data-readonly="1"' : ''}>
          <svg class="pattern-svg" viewBox="0 0 ${size} ${size}">${linesSvg}</svg>
          ${nodesHtml}
        </div>
        ${
          readOnly
            ? `<div class="muted">${seq.length ? 'Secuencia: ' + seq.map((n) => n + 1).join(' → ') : 'Sin patrón registrado'}</div>`
            : `<div style="display:flex;gap:8px;align-items:center;">
                 <span class="muted">${seq.length ? 'Patrón: ' + seq.map((n) => n + 1).join(' → ') : 'Desliza o toca los puntos'}</span>
                 <button type="button" class="btn btn-outline btn-compact" id="${idPrefix}-clear">Limpiar</button>
               </div>`
        }
      </div>
    `;
  }

  function bindPatternPad(idPrefix, getPattern, setPattern) {
    const pad = document.getElementById(`${idPrefix}-pad`);
    if (!pad || pad.getAttribute('data-readonly') === '1') return;

    let drawing = false;
    const size = 220;

    function hitNode(clientX, clientY) {
      const rect = pad.getBoundingClientRect();
      const x = ((clientX - rect.left) / rect.width) * size;
      const y = ((clientY - rect.top) / rect.height) * size;
      for (let i = 0; i < 9; i++) {
        const c = patternCoords(i, size);
        const dist = Math.hypot(x - c.x, y - c.y);
        if (dist <= 26) return i;
      }
      return -1;
    }

    function updateVisual(seq) {
      const svg = pad.querySelector('.pattern-svg');
      const pts = seq.map((idx) => patternCoords(idx, size));
      let lines = '';
      for (let i = 0; i < pts.length - 1; i++) {
        lines += `<line x1="${pts[i].x}" y1="${pts[i].y}" x2="${pts[i + 1].x}" y2="${pts[i + 1].y}" stroke="#1D4ED8" stroke-width="5" stroke-linecap="round" />`;
      }
      svg.innerHTML = lines;
      pad.querySelectorAll('.pattern-node').forEach((node, idx) => {
        const pos = seq.indexOf(idx);
        node.classList.toggle('selected', pos !== -1);
        node.textContent = pos !== -1 ? String(pos + 1) : String(idx + 1);
      });
      const labelEl = pad.parentElement.querySelector('.muted');
      if (labelEl) {
        labelEl.textContent = seq.length ? 'Patrón: ' + seq.map((n) => n + 1).join(' → ') : 'Desliza o toca los puntos';
      }
    }

    pad.addEventListener('pointerdown', (e) => {
      e.preventDefault();
      drawing = true;
      pad.setPointerCapture(e.pointerId);
      const hit = hitNode(e.clientX, e.clientY);
      if (hit !== -1) {
        const next = [hit];
        setPattern(next);
        updateVisual(next);
      }
    });

    pad.addEventListener('pointermove', (e) => {
      if (!drawing) return;
      const hit = hitNode(e.clientX, e.clientY);
      if (hit !== -1) {
        const cur = getPattern();
        if (!cur.includes(hit)) {
          const next = [...cur, hit];
          setPattern(next);
          updateVisual(next);
        }
      }
    });

    const endDraw = () => {
      drawing = false;
    };
    pad.addEventListener('pointerup', endDraw);
    pad.addEventListener('pointercancel', endDraw);

    const clearBtn = document.getElementById(`${idPrefix}-clear`);
    if (clearBtn) {
      clearBtn.addEventListener('click', () => {
        setPattern([]);
        updateVisual([]);
      });
    }
  }

  // ==================== Screen: Orders Dashboard ====================
  function renderOrdersDashboard(container) {
    const today = Date.now();
    const pendingCount = state.orders.filter((o) => isPendingStatus(o.status)).length;
    const dueTodayCount = state.orders.filter((o) => o.status !== 'ENTREGADO' && isSameLocalDay(o.estimatedDeliveryMillis, today)).length;
    const readyCount = state.orders.filter((o) => o.status === 'LISTO_PARA_ENTREGAR').length;

    const q = ui.dashboardSearch.trim().toLowerCase();
    const filtered = [...state.orders]
      .filter((o) => {
        if (ui.dashboardFilter === 'PENDIENTES' && !isPendingStatus(o.status)) return false;
        if (ui.dashboardFilter === 'HOY' && !(o.status !== 'ENTREGADO' && isSameLocalDay(o.estimatedDeliveryMillis, today))) return false;
        if (ui.dashboardFilter === 'LISTOS' && !isCompletedOrReady(o.status)) return false;
        if (ui.dashboardFilter.startsWith('STATUS:')) {
          const st = ui.dashboardFilter.replace('STATUS:', '');
          if (o.status !== st) return false;
        }
        if (!q) return true;
        return (
          o.orderCode.toLowerCase().includes(q) ||
          o.clientName.toLowerCase().includes(q) ||
          o.clientPhone.toLowerCase().includes(q) ||
          o.deviceModel.toLowerCase().includes(q) ||
          o.reportedIssue.toLowerCase().includes(q)
        );
      })
      .sort((a, b) => (b.createdAtMillis || 0) - (a.createdAtMillis || 0));

    const cur = state.settings.currency;
    const activeOrdersCount = countActiveOrders(state.orders);
    const vipSummary = getVipStatusSummary(vipLicense, activeOrdersCount, Date.now(), testerBetaMode);
    const loggedIn = isAuthLoggedIn(authSession);

    container.innerHTML = `
      <div class="stack">
        <div class="account-status-strip ${vipSummary.isVip ? 'is-vip' : ''}" id="dashboard-account-vip-strip" role="button" tabindex="0">
          <div>
            <div style="font-weight:800;font-size:0.92rem;color:${vipSummary.isVip ? '#065F46' : 'var(--ink)'};">
              ${vipSummary.isVip ? '👑' : '👤'} ${escapeHtml(vipSummary.headline)}
              ${loggedIn ? ` · <span class="muted" style="font-weight:600;">${escapeHtml(authSession.email)}</span>` : ''}
            </div>
            <div class="muted" style="font-size:0.8rem;">
              ${escapeHtml(vipSummary.detail)}${!loggedIn ? ' · Toca para iniciar sesión y respaldar en la nube' : ''}
            </div>
          </div>
          <div style="display:flex;align-items:center;gap:6px;">
            ${vipSummary.isVip ? '<span class="badge badge-listo">Ilimitado</span>' : '<span class="badge-pro">PRO / VIP</span>'}
          </div>
        </div>

        <div class="grid-3">
          <button type="button" class="kpi-card ${ui.dashboardFilter === 'PENDIENTES' ? 'active-kpi' : ''}" data-kpi="PENDIENTES">
            <div class="kpi-label">Pendientes</div>
            <div class="kpi-value" style="color:#1D4ED8">${pendingCount}</div>
          </button>
          <button type="button" class="kpi-card ${ui.dashboardFilter === 'HOY' ? 'active-kpi' : ''}" data-kpi="HOY">
            <div class="kpi-label">Para entregar hoy</div>
            <div class="kpi-value" style="color:#B45309">${dueTodayCount}</div>
          </button>
          <button type="button" class="kpi-card ${ui.dashboardFilter === 'LISTOS' ? 'active-kpi' : ''}" data-kpi="LISTOS">
            <div class="kpi-label">Listos para retirar</div>
            <div class="kpi-value" style="color:#047857">${readyCount}</div>
          </button>
        </div>

        <div class="quick-tools-grid">
          <button type="button" class="quick-tool-btn" id="dashboard-open-calc-btn">
            <div>
              <div style="font-weight:800;font-size:0.9rem;">🧮 Calculadora de Presupuestos</div>
              <div class="muted" style="font-size:0.76rem;">Mercado Pago, tarjetas y cuotas</div>
            </div>
            <span style="font-weight:900;color:var(--primary);">Abrir →</span>
          </button>
          <button type="button" class="quick-tool-btn" id="dashboard-open-tracking-btn">
            <div>
              <div style="font-weight:800;font-size:0.9rem;">🔍 Consultar mi Reparación</div>
              <div class="muted" style="font-size:0.76rem;">Modo Mostrador / Seguimiento público</div>
            </div>
            <span style="font-weight:900;color:var(--primary);">Ver →</span>
          </button>
        </div>

        <div class="card stack">
          <input type="search" id="dashboard-search" class="input" placeholder="Buscar por código (ORD-...), cliente, teléfono, modelo o falla..." value="${escapeHtml(ui.dashboardSearch)}" />
          <div class="chip-row">
            <button type="button" class="filter-chip ${ui.dashboardFilter === 'TODAS' ? 'active' : ''}" data-filter="TODAS">Todas (${state.orders.length})</button>
            <button type="button" class="filter-chip ${ui.dashboardFilter === 'HOY' ? 'active' : ''}" data-filter="HOY">Hoy (${dueTodayCount})</button>
            <button type="button" class="filter-chip ${ui.dashboardFilter === 'PENDIENTES' ? 'active' : ''}" data-filter="PENDIENTES">Pendientes (${pendingCount})</button>
            <button type="button" class="filter-chip ${ui.dashboardFilter === 'LISTOS' ? 'active' : ''}" data-filter="LISTOS">Listos / Entregados</button>
            ${ORDER_STATUSES.map(
              (s) =>
                `<button type="button" class="filter-chip ${ui.dashboardFilter === 'STATUS:' + s.key ? 'active' : ''}" data-filter="STATUS:${s.key}">${s.label}</button>`
            ).join('')}
          </div>
        </div>

        ${(() => {
          const activeTip = WORKSHOP_TIPS[ui.tipIndex % WORKSHOP_TIPS.length];
          return `
            <section class="tip-banner" aria-label="Tip del día para el taller">
              <button type="button" class="tip-banner-header" id="dashboard-tip-toggle" aria-expanded="${!ui.tipCollapsed}">
                <span class="tip-banner-title-row">
                  <span>💡</span>
                  <strong style="font-size:0.9rem;">Tip del día para el taller</strong>
                  <span class="tip-banner-count">${(ui.tipIndex % WORKSHOP_TIPS.length) + 1}/${WORKSHOP_TIPS.length}</span>
                </span>
                <span class="muted" style="font-size:0.82rem;font-weight:700;">${ui.tipCollapsed ? 'Mostrar ▾' : 'Ocultar ▴'}</span>
              </button>
              ${
                !ui.tipCollapsed
                  ? `<div class="tip-banner-body">
                       <strong style="font-size:0.92rem;color:#92400E;">${escapeHtml(activeTip.title)}</strong>
                       <div class="muted" style="color:#475569;">${escapeHtml(activeTip.message)}</div>
                       <div class="tip-banner-footer">
                         <button type="button" class="btn btn-outline btn-compact" id="dashboard-next-tip-btn">↻ Siguiente tip</button>
                       </div>
                     </div>`
                  : ''
              }
            </section>
          `;
        })()}

        ${
          filtered.length === 0
            ? `<div class="card" style="text-align:center;padding:32px 16px;">
                 <div style="font-size:2rem;margin-bottom:8px;">📱</div>
                 <h3 class="section-title">${state.orders.length === 0 ? 'Todavía no hay órdenes cargadas' : 'Sin resultados para este filtro'}</h3>
                 <p class="muted" style="margin:8px 0 16px;">${
                   state.orders.length === 0
                     ? 'Crea la primera orden de reparación o carga un respaldo .json en Ajustes.'
                     : 'Prueba quitando el filtro o cambiando el texto de búsqueda.'
                 }</p>
                 <button type="button" class="btn btn-primary" id="empty-new-order-btn">+ Nueva Orden ${canCreateNewOrder(state.orders, vipLicense, Date.now(), testerBetaMode) ? '' : '<span class="badge-pro" style="margin-left:6px;">PRO</span>'}</button>
               </div>`
            : filtered
                .map((order) => {
                  const st = ORDER_STATUSES.find((s) => s.key === order.status) || ORDER_STATUSES[0];
                  const pay = PAYMENT_STATUSES.find((p) => p.key === order.paymentStatus) || PAYMENT_STATUSES[0];
                  const payMetrics = computePaymentMetrics(order);
                  const warranty =
                    order.status === 'ENTREGADO'
                      ? evaluateWarranty(order.deliveredAtMillis || order.updatedAtMillis || order.createdAtMillis)
                      : null;
                  return `
                  <article class="card order-card" data-order-id="${order.id}">
                    <div class="card-header-row">
                      <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                        <span class="badge badge-code">${escapeHtml(order.orderCode)}</span>
                        <span class="badge ${st.badgeClass}">${st.label}</span>
                        <span class="badge ${pay.badgeClass}">${pay.label}</span>
                      </div>
                      <span class="muted">${formatDate(order.estimatedDeliveryMillis)}</span>
                    </div>

                    ${
                      order.labels && order.labels.length
                        ? `<div class="chip-row" style="margin-top:8px;">
                             ${order.labels.map((l) => `<span class="tag-pill tag-${l.colorOption || 'BLUE'}">${escapeHtml(l.name)}</span>`).join('')}
                           </div>`
                        : ''
                    }

                    <div style="margin-top:10px;">
                      <div style="font-weight:800;font-size:1.03rem;">${escapeHtml(order.deviceModel)} — ${escapeHtml(order.clientName)}</div>
                      <div class="muted" style="margin-top:2px;">📞 ${escapeHtml(order.clientPhone)} · Falla: ${escapeHtml(order.reportedIssue)}</div>
                    </div>

                    ${
                      warranty
                        ? `<div style="margin-top:8px;">
                             <span class="badge ${warranty.active ? 'badge-warranty-ok' : 'badge-warranty-exp'}">
                               ${warranty.active ? `🛡️ Garantía vigente: quedan ${warranty.remainingDays} días` : `⚠️ Garantía vencida hace ${warranty.daysExpired} días`}
                             </span>
                           </div>`
                        : ''
                    }

                    <div class="order-meta-grid">
                      <div>
                        <div class="meta-item-label">Presupuesto / Saldo</div>
                        <div class="meta-item-value mono">${formatCurrency(order.estimatedBudget, cur)} <span class="muted">(Resta ${formatCurrency(payMetrics.remaining, cur)})</span></div>
                      </div>
                      <div style="text-align:right;">
                        <div class="meta-item-label">Ganancia neta</div>
                        <div class="meta-item-value mono" style="color:#047857">${formatCurrency((order.estimatedBudget || 0) - (order.internalPartCost || 0), cur)}</div>
                      </div>
                    </div>
                  </article>
                `;
                })
                .join('')
        }
      </div>
    `;

    const searchInput = document.getElementById('dashboard-search');
    if (searchInput) {
      searchInput.addEventListener('input', (e) => {
        ui.dashboardSearch = e.target.value;
        const pos = e.target.selectionStart;
        renderOrdersDashboard(container);
        const ref = document.getElementById('dashboard-search');
        if (ref) {
          ref.focus();
          if (pos != null) ref.setSelectionRange(pos, pos);
        }
      });
    }

    container.querySelectorAll('[data-kpi]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const target = btn.getAttribute('data-kpi');
        ui.dashboardFilter = ui.dashboardFilter === target ? 'TODAS' : target;
        renderOrdersDashboard(container);
      });
    });

    container.querySelectorAll('[data-filter]').forEach((btn) => {
      btn.addEventListener('click', () => {
        ui.dashboardFilter = btn.getAttribute('data-filter');
        renderOrdersDashboard(container);
      });
    });

    container.querySelectorAll('[data-order-id]').forEach((card) => {
      card.addEventListener('click', () => {
        ui.selectedOrderId = Number(card.getAttribute('data-order-id'));
        render();
      });
    });

    const tipToggleBtn = document.getElementById('dashboard-tip-toggle');
    if (tipToggleBtn) {
      tipToggleBtn.addEventListener('click', () => {
        ui.tipCollapsed = !ui.tipCollapsed;
        try {
          localStorage.setItem('tallerfix_tip_collapsed', String(ui.tipCollapsed));
        } catch (_e) {
          // Ignore storage error
        }
        renderOrdersDashboard(container);
      });
    }

    const nextTipBtn = document.getElementById('dashboard-next-tip-btn');
    if (nextTipBtn) {
      nextTipBtn.addEventListener('click', () => {
        ui.tipIndex = (ui.tipIndex + 1) % WORKSHOP_TIPS.length;
        renderOrdersDashboard(container);
      });
    }

    const emptyNew = document.getElementById('empty-new-order-btn');
    if (emptyNew) emptyNew.addEventListener('click', () => startNewOrder(null));

    const accStrip = document.getElementById('dashboard-account-vip-strip');
    if (accStrip) {
      accStrip.addEventListener('click', () => openAccountVipModal(isAuthLoggedIn(authSession) ? 'vip' : 'account'));
    }

    const calcQuickBtn = document.getElementById('dashboard-open-calc-btn');
    if (calcQuickBtn) {
      calcQuickBtn.addEventListener('click', () => openBudgetCalculatorModal());
    }

    const trackQuickBtn = document.getElementById('dashboard-open-tracking-btn');
    if (trackQuickBtn) {
      trackQuickBtn.addEventListener('click', () => switchNav('tracking'));
    }
  }

  // ==================== Screen: New / Edit Order Form ====================
  function startNewOrder(prefillClient, prefillQuote, prefillDeviceModel) {
    if (!canCreateNewOrder(state.orders, vipLicense, Date.now(), testerBetaMode)) {
      openAccountVipModal('vip', 'Órdenes ilimitadas (superaste las 15 activas del Plan Gratuito)');
      return;
    }
    const existingCodes = state.orders.map((o) => o.orderCode);
    ui.activeTab = 'orders';
    ui.selectedOrderId = null;
    ui.editingOrderId = 'NEW';
    ui.draftOrder = {
      orderCode: generateOrderCode(existingCodes),
      clientName: prefillClient ? prefillClient.clientName : '',
      clientPhone: prefillClient ? prefillClient.clientPhone : '',
      deviceModel: prefillDeviceModel ? String(prefillDeviceModel) : '',
      reportedIssue: prefillQuote && prefillQuote.reportedIssue ? String(prefillQuote.reportedIssue) : '',
      estimatedDeliveryMillis: Date.now() + 86400000,
      estimatedBudget:
        prefillQuote && prefillQuote.estimatedBudget != null && Number(prefillQuote.estimatedBudget) > 0
          ? String(prefillQuote.estimatedBudget)
          : '',
      internalPartCost:
        prefillQuote && prefillQuote.internalPartCost != null && Number(prefillQuote.internalPartCost) > 0
          ? String(prefillQuote.internalPartCost)
          : '',
      usedSparePartId: '',
      paymentStatus: 'PENDIENTE',
      advancePaymentAmount: '',
      unlockPinOrPassword: '',
      unlockPattern: [],
      receptionCheck: defaultReceptionCheck(),
      labels: [],
      repairNotes: prefillQuote && prefillQuote.repairNotes ? String(prefillQuote.repairNotes) : '',
      ownershipDeclared: true,
      clientSignatureBase64: ''
    };
    render();
  }

  function startEditOrder(order) {
    ui.editingOrderId = order.id;
    ui.draftOrder = {
      orderCode: order.orderCode,
      clientName: order.clientName,
      clientPhone: order.clientPhone,
      deviceModel: order.deviceModel,
      reportedIssue: order.reportedIssue,
      estimatedDeliveryMillis: order.estimatedDeliveryMillis,
      estimatedBudget: order.estimatedBudget ? String(order.estimatedBudget) : '',
      internalPartCost: order.internalPartCost ? String(order.internalPartCost) : '',
      usedSparePartId: order.usedSparePartId ? String(order.usedSparePartId) : '',
      paymentStatus: order.paymentStatus || 'PENDIENTE',
      advancePaymentAmount: order.advancePaymentAmount ? String(order.advancePaymentAmount) : '',
      unlockPinOrPassword: order.unlockPinOrPassword || '',
      unlockPattern: Array.isArray(order.unlockPattern) ? [...order.unlockPattern] : [],
      receptionCheck: { ...defaultReceptionCheck(), ...(order.receptionCheck || {}) },
      labels: Array.isArray(order.labels) ? order.labels.map((l) => ({ ...l })) : [],
      repairNotes: order.repairNotes || '',
      ownershipDeclared: order.ownershipDeclared !== false,
      clientSignatureBase64: stripSignatureDataUrlPrefix(order.clientSignatureBase64 || '')
    };
    render();
  }

  function renderOrderForm(container) {
    const d = ui.draftOrder;
    const isNew = ui.editingOrderId === 'NEW';
    const cur = state.settings.currency;
    const budget = Math.max(0, parseFloat(d.estimatedBudget) || 0);
    const cost = Math.max(0, parseFloat(d.internalPartCost) || 0);
    const netProfit = budget - cost;
    const payMetrics = computePaymentMetrics({
      estimatedBudget: budget,
      paymentStatus: d.paymentStatus,
      advancePaymentAmount: parseFloat(d.advancePaymentAmount) || 0
    });

    const frequentClients = extractFrequentClients(state.orders);
    const suggestions = isNew ? findClientSuggestions(frequentClients, d.clientName, d.clientPhone) : [];

    container.innerHTML = `
      <form id="order-form" class="stack">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;">
          <button type="button" class="btn btn-outline btn-compact" id="form-cancel-btn">← Volver</button>
          <span class="badge badge-code">${escapeHtml(d.orderCode)}</span>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <h2 class="section-title">1. Cliente y Equipo</h2>
            ${isNew ? `<button type="button" class="btn btn-outline btn-compact" id="regen-code-btn">🎲 Nuevo código</button>` : ''}
          </div>

          <div class="grid-2">
            <div class="form-group">
              <label class="form-label" for="f-client-name">Nombre del cliente *</label>
              <input id="f-client-name" class="input" required placeholder="Ej. Juan Pérez" value="${escapeHtml(d.clientName)}" />
            </div>
            <div class="form-group">
              <label class="form-label" for="f-client-phone">WhatsApp / Teléfono *</label>
              <input id="f-client-phone" class="input" type="tel" required placeholder="Ej. 11 2753-7869" value="${escapeHtml(d.clientPhone)}" />
            </div>
          </div>

          <div id="client-suggestions-box">${renderSuggestionsHtml(suggestions)}</div>

          <div class="grid-2">
            <div class="form-group">
              <label class="form-label" for="f-device-model">Modelo del celular *</label>
              <input id="f-device-model" class="input" required placeholder="Ej. Samsung A20s / iPhone 13" value="${escapeHtml(d.deviceModel)}" />
              <button type="button" class="btn btn-outline-primary btn-compact" id="form-identify-model-btn" style="margin-top:6px;width:100%;">
                🔎 ¿No sabés el modelo? Identificar por código o foto
              </button>
            </div>
            <div class="form-group">
              <label class="form-label" for="f-delivery-date">Fecha estimada de entrega *</label>
              <input id="f-delivery-date" class="input" type="date" required value="${toDateInputValue(d.estimatedDeliveryMillis)}" />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label" for="f-reported-issue">Falla reportada *</label>
            <textarea id="f-reported-issue" class="textarea" required placeholder="Ej. Pantalla astillada, no carga o se mojó...">${escapeHtml(d.reportedIssue)}</textarea>
          </div>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <h2 class="section-title">2. Presupuesto, Repuesto y Pago</h2>
            <button type="button" class="btn btn-outline-primary btn-compact" id="form-pick-tarifario-btn">📋 Elegir del Tarifario</button>
          </div>
          <div class="form-group">
            <label class="form-label" for="f-spare-part">Usar repuesto del inventario (opcional)</label>
            <select id="f-spare-part" class="select">
              <option value="">— Sin seleccionar / Ingresar costo manual —</option>
              ${state.spareParts
                .map(
                  (p) =>
                    `<option value="${p.id}" ${String(p.id) === String(d.usedSparePartId) ? 'selected' : ''}>${escapeHtml(p.name)} (${escapeHtml(p.compatibleModel)}) · Stock: ${p.stockQuantity} · ${formatCurrency(p.unitCost, cur)}</option>`
                )
                .join('')}
            </select>
          </div>

          <div class="grid-2">
            <div class="form-group">
              <label class="form-label" for="f-budget">Precio cobrado al cliente (${cur}) *</label>
              <input id="f-budget" class="input" type="number" step="0.01" min="0" required placeholder="0.00" value="${escapeHtml(d.estimatedBudget)}" />
            </div>
            <div class="form-group">
              <label class="form-label" for="f-part-cost">Costo de repuesto interno (${cur})</label>
              <input id="f-part-cost" class="input" type="number" step="0.01" min="0" placeholder="0.00" value="${escapeHtml(d.internalPartCost)}" />
            </div>
          </div>

          <div class="profit-box card-header-row">
            <span style="font-weight:700;">Ganancia neta estimada (uso interno):</span>
            <span id="live-net-profit" class="mono" style="font-size:1.15rem;font-weight:800;">${formatCurrency(netProfit, cur)}</span>
          </div>

          <div class="form-group">
            <label class="form-label">Estado de pago</label>
            <div class="chip-row">
              ${PAYMENT_STATUSES.map(
                (ps) =>
                  `<button type="button" class="filter-chip ${d.paymentStatus === ps.key ? 'active' : ''}" data-pay-status="${ps.key}">${ps.label}</button>`
              ).join('')}
            </div>
          </div>

          <div id="advance-payment-wrap" class="form-group ${d.paymentStatus === 'SENADO' ? '' : 'hidden'}" style="${d.paymentStatus === 'SENADO' ? '' : 'display:none;'}">
            <label class="form-label" for="f-advance">Monto adelantado / seña (${cur})</label>
            <input id="f-advance" class="input" type="number" step="0.01" min="0" placeholder="0.00" value="${escapeHtml(d.advancePaymentAmount)}" />
          </div>

          <div class="card-subtle card-header-row">
            <span class="muted">Saldo restante a cobrar:</span>
            <strong id="live-remaining-balance" class="mono" style="font-size:1.05rem;">${formatCurrency(payMetrics.remaining, cur)}</strong>
          </div>
        </div>

        <div class="card stack">
          <h2 class="section-title">3. Acceso y Checklist de Recepción</h2>
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label" for="f-pin">PIN / Contraseña de desbloqueo</label>
              <input id="f-pin" class="input" placeholder="Ej. 1234 o Sin clave" value="${escapeHtml(d.unlockPinOrPassword)}" />
            </div>
            <div>
              <div class="form-label" style="margin-bottom:6px;text-align:center;">Patrón de desbloqueo (3x3)</div>
              ${renderPatternHtml(d.unlockPattern, 'form-pattern', false)}
            </div>
          </div>

          <div>
            <div class="form-label" style="margin-bottom:6px;">Checklist interactivo (toca para cambiar: ⚪ Sin probar → ✅ Funciona → ❌ No funciona)</div>
            <div class="checklist-grid">
              ${CHECK_ITEMS.map((item) => {
                const val = d.receptionCheck[item.key] || 'SIN_PROBAR';
                const icon = val === 'FUNCIONA' ? '✅' : val === 'NO_FUNCIONA' ? '❌' : '⚪';
                const lbl = val === 'FUNCIONA' ? 'Funciona' : val === 'NO_FUNCIONA' ? 'No funciona' : 'Sin probar';
                return `
                  <button type="button" class="check-tile state-${val}" data-check-key="${item.key}">
                    <span>${item.label}</span>
                    <span>${icon} ${lbl}</span>
                  </button>
                `;
              }).join('')}
            </div>
          </div>
        </div>

        <div class="card stack">
          <h2 class="section-title">4. Etiquetas y Notas</h2>
          <div class="chip-row">
            ${state.workshopTags
              .map((tag) => {
                const active = d.labels.some((l) => l.name.toLowerCase() === tag.name.toLowerCase());
                return `<button type="button" class="filter-chip ${active ? 'active' : ''}" data-form-tag="${escapeHtml(tag.name)}" data-form-tag-color="${tag.colorOption}">${escapeHtml(tag.name)}</button>`;
              })
              .join('')}
          </div>
          <div class="form-group">
            <label class="form-label" for="f-repair-notes">Notas técnicas / Trabajo realizado</label>
            <textarea id="f-repair-notes" class="textarea" placeholder="Observaciones iniciales o trabajo efectuado...">${escapeHtml(d.repairNotes)}</textarea>
          </div>
        </div>

        <div class="card ownership-card">
          <label class="ownership-checkbox-row" for="f-ownership-declared">
            <input type="checkbox" id="f-ownership-declared" ${d.ownershipDeclared !== false ? 'checked' : ''} />
            <div>
              <div style="font-weight:800;color:var(--ink);">${escapeHtml(OWNERSHIP_DECLARATION_LABEL)}</div>
              <div class="muted" style="margin-top:3px;">${escapeHtml(OWNERSHIP_FRP_DISCLAIMER_TEXT)}</div>
            </div>
          </label>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <div>
              <h2 class="section-title">5. Firma Digital del Cliente (Conformidad)</h2>
              <div class="muted" style="font-size:0.8rem;">Se incrustará automáticamente en el comprobante PDF impreso.</div>
            </div>
            <span class="badge ${d.clientSignatureBase64 ? 'badge-listo' : 'badge-recibido'}">${d.clientSignatureBase64 ? 'Firmado ✓' : 'Opcional'}</span>
          </div>
          <div class="signature-preview-box" id="form-signature-preview">
            ${
              d.clientSignatureBase64
                ? `<img src="${escapeHtml(toSignatureDataUrl(d.clientSignatureBase64))}" alt="Firma digital del cliente" />`
                : `<span class="muted">Sin firma registrada todavía</span>`
            }
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline-primary" id="form-open-sign-btn" style="flex:1;">
              ✍️ ${d.clientSignatureBase64 ? 'Volver a firmar' : 'Firma del Cliente'}
            </button>
            ${
              d.clientSignatureBase64
                ? `<button type="button" class="btn btn-outline-danger btn-compact" id="form-clear-sign-btn">🗑️ Quitar</button>`
                : ''
            }
          </div>
        </div>

        <button type="submit" class="btn btn-primary btn-full">${isNew ? 'Guardar Orden de Reparación' : 'Guardar Cambios'}</button>
      </form>
    `;

    function renderSuggestionsHtml(list) {
      if (!list || list.length === 0) return '';
      return `
        <div class="autocomplete-list">
          ${list
            .map(
              (c, idx) => `
            <button type="button" class="autocomplete-item" data-suggest-idx="${idx}">
              <span><strong>${escapeHtml(c.clientName)}</strong> · ${escapeHtml(c.clientPhone)}</span>
              <span class="badge badge-diagnostico">${c.orderCount} ${c.orderCount === 1 ? 'orden' : 'órdenes'}</span>
            </button>
          `
            )
            .join('')}
        </div>
      `;
    }

    function refreshSuggestions() {
      if (!isNew) return;
      const box = document.getElementById('client-suggestions-box');
      if (!box) return;
      const list = findClientSuggestions(frequentClients, d.clientName, d.clientPhone);
      box.innerHTML = renderSuggestionsHtml(list);
      box.querySelectorAll('[data-suggest-idx]').forEach((btn) => {
        btn.addEventListener('click', () => {
          const picked = list[Number(btn.getAttribute('data-suggest-idx'))];
          if (!picked) return;
          d.clientName = picked.clientName;
          d.clientPhone = picked.clientPhone;
          document.getElementById('f-client-name').value = picked.clientName;
          document.getElementById('f-client-phone').value = picked.clientPhone;
          box.innerHTML = '';
        });
      });
    }

    function refreshMoneySummary() {
      const b = Math.max(0, parseFloat(d.estimatedBudget) || 0);
      const c = Math.max(0, parseFloat(d.internalPartCost) || 0);
      const net = document.getElementById('live-net-profit');
      if (net) net.textContent = formatCurrency(b - c, cur);
      const pm = computePaymentMetrics({
        estimatedBudget: b,
        paymentStatus: d.paymentStatus,
        advancePaymentAmount: parseFloat(d.advancePaymentAmount) || 0
      });
      const rem = document.getElementById('live-remaining-balance');
      if (rem) rem.textContent = formatCurrency(pm.remaining, cur);
    }

    document.getElementById('form-cancel-btn').addEventListener('click', () => {
      ui.editingOrderId = null;
      ui.draftOrder = null;
      render();
    });

    const regenBtn = document.getElementById('regen-code-btn');
    if (regenBtn) {
      regenBtn.addEventListener('click', () => {
        d.orderCode = generateOrderCode(state.orders.map((o) => o.orderCode));
        renderOrderForm(container);
      });
    }

    document.getElementById('f-client-name').addEventListener('input', (e) => {
      d.clientName = e.target.value;
      refreshSuggestions();
    });
    document.getElementById('f-client-phone').addEventListener('input', (e) => {
      d.clientPhone = e.target.value;
      refreshSuggestions();
    });
    document.getElementById('f-device-model').addEventListener('input', (e) => (d.deviceModel = e.target.value));
    const identifyModelBtn = document.getElementById('form-identify-model-btn');
    if (identifyModelBtn) {
      identifyModelBtn.addEventListener('click', () => {
        openModelIdentifierModal((pickedModel) => {
          d.deviceModel = pickedModel;
          const devEl = document.getElementById('f-device-model');
          if (devEl) devEl.value = pickedModel;
          showToast(`Modelo seleccionado: ${pickedModel}`, 'success');
        });
      });
    }
    document.getElementById('f-delivery-date').addEventListener('change', (e) => (d.estimatedDeliveryMillis = fromDateInputValue(e.target.value)));
    document.getElementById('f-reported-issue').addEventListener('input', (e) => (d.reportedIssue = e.target.value));
    document.getElementById('f-pin').addEventListener('input', (e) => (d.unlockPinOrPassword = e.target.value));
    document.getElementById('f-repair-notes').addEventListener('input', (e) => (d.repairNotes = e.target.value));
    const ownershipCb = document.getElementById('f-ownership-declared');
    if (ownershipCb) {
      ownershipCb.addEventListener('change', (e) => {
        d.ownershipDeclared = Boolean(e.target.checked);
      });
    }

    const pickTarifarioBtn = document.getElementById('form-pick-tarifario-btn');
    if (pickTarifarioBtn) {
      pickTarifarioBtn.addEventListener('click', () => {
        openTarifarioPickerModal((item) => {
          d.estimatedBudget = String(item.price);
          const budgetInput = document.getElementById('f-budget');
          if (budgetInput) budgetInput.value = d.estimatedBudget;

          const curIssue = String(d.reportedIssue || '').trim();
          if (!curIssue) {
            d.reportedIssue = item.name;
          } else if (!curIssue.toLowerCase().includes(item.name.toLowerCase())) {
            d.reportedIssue = `${curIssue} · ${item.name}`;
          }
          const issueInput = document.getElementById('f-reported-issue');
          if (issueInput) issueInput.value = d.reportedIssue;
          refreshMoneySummary();
          showToast(`Servicio aplicado: ${item.name}`, 'success');
        });
      });
    }

    document.getElementById('f-spare-part').addEventListener('change', (e) => {
      d.usedSparePartId = e.target.value;
      const part = state.spareParts.find((p) => String(p.id) === String(d.usedSparePartId));
      if (part) {
        d.internalPartCost = String(part.unitCost);
        document.getElementById('f-part-cost').value = d.internalPartCost;
      }
      refreshMoneySummary();
    });

    document.getElementById('f-budget').addEventListener('input', (e) => {
      d.estimatedBudget = e.target.value;
      refreshMoneySummary();
    });
    document.getElementById('f-part-cost').addEventListener('input', (e) => {
      d.internalPartCost = e.target.value;
      refreshMoneySummary();
    });
    document.getElementById('f-advance').addEventListener('input', (e) => {
      d.advancePaymentAmount = e.target.value;
      refreshMoneySummary();
    });

    container.querySelectorAll('[data-pay-status]').forEach((btn) => {
      btn.addEventListener('click', () => {
        d.paymentStatus = btn.getAttribute('data-pay-status');
        container.querySelectorAll('[data-pay-status]').forEach((b) => b.classList.toggle('active', b === btn));
        const advWrap = document.getElementById('advance-payment-wrap');
        advWrap.style.display = d.paymentStatus === 'SENADO' ? 'flex' : 'none';
        refreshMoneySummary();
      });
    });

    container.querySelectorAll('[data-check-key]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const key = btn.getAttribute('data-check-key');
        const curVal = d.receptionCheck[key] || 'SIN_PROBAR';
        const nextVal = CHECK_STATES[(CHECK_STATES.indexOf(curVal) + 1) % CHECK_STATES.length];
        d.receptionCheck[key] = nextVal;
        const icon = nextVal === 'FUNCIONA' ? '✅' : nextVal === 'NO_FUNCIONA' ? '❌' : '⚪';
        const lbl = nextVal === 'FUNCIONA' ? 'Funciona' : nextVal === 'NO_FUNCIONA' ? 'No funciona' : 'Sin probar';
        btn.className = `check-tile state-${nextVal}`;
        btn.querySelectorAll('span')[1].textContent = `${icon} ${lbl}`;
      });
    });

    container.querySelectorAll('[data-form-tag]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const tagName = btn.getAttribute('data-form-tag');
        const colorOption = btn.getAttribute('data-form-tag-color');
        const idx = d.labels.findIndex((l) => l.name.toLowerCase() === tagName.toLowerCase());
        if (idx >= 0) {
          d.labels.splice(idx, 1);
          btn.classList.remove('active');
        } else {
          d.labels.push({ name: tagName, colorOption });
          btn.classList.add('active');
        }
      });
    });

    bindPatternPad(
      'form-pattern',
      () => d.unlockPattern,
      (next) => {
        d.unlockPattern = next;
      }
    );

    const formSignBtn = document.getElementById('form-open-sign-btn');
    if (formSignBtn) {
      formSignBtn.addEventListener('click', () => {
        openSignaturePadModal((base64) => {
          d.clientSignatureBase64 = stripSignatureDataUrlPrefix(base64);
          renderOrderForm(container);
        });
      });
    }
    const formClearSignBtn = document.getElementById('form-clear-sign-btn');
    if (formClearSignBtn) {
      formClearSignBtn.addEventListener('click', () => {
        d.clientSignatureBase64 = '';
        renderOrderForm(container);
      });
    }

    refreshSuggestions();

    document.getElementById('order-form').addEventListener('submit', (e) => {
      e.preventDefault();
      if (!d.clientName.trim() || !d.clientPhone.trim() || !d.deviceModel.trim() || !d.reportedIssue.trim()) {
        showToast('Completa los campos obligatorios marcados con *.', 'error');
        return;
      }
      const now = Date.now();
      const selectedPart = d.usedSparePartId
        ? state.spareParts.find((p) => String(p.id) === String(d.usedSparePartId))
        : null;

      if (isNew) {
        if (selectedPart && selectedPart.stockQuantity > 0) {
          selectedPart.stockQuantity -= 1;
          selectedPart.updatedAtMillis = now;
        }
        const newOrder = {
          id: now,
          orderCode: d.orderCode,
          createdAtMillis: now,
          clientName: d.clientName.trim(),
          clientPhone: d.clientPhone.trim(),
          deviceModel: d.deviceModel.trim(),
          reportedIssue: d.reportedIssue.trim(),
          estimatedDeliveryMillis: d.estimatedDeliveryMillis,
          estimatedBudget: Math.max(0, parseFloat(d.estimatedBudget) || 0),
          internalPartCost: Math.max(0, parseFloat(d.internalPartCost) || 0),
          receptionCheck: { ...d.receptionCheck },
          status: 'RECIBIDO',
          repairNotes: d.repairNotes.trim(),
          updatedAtMillis: now,
          unlockPinOrPassword: d.unlockPinOrPassword.trim(),
          unlockPattern: [...d.unlockPattern],
          photoPaths: [],
          usedSparePartId: selectedPart ? selectedPart.id : null,
          usedSparePartName: selectedPart ? selectedPart.name : '',
          deliveredAtMillis: null,
          labels: d.labels.map((l) => ({ ...l })),
          paymentStatus: d.paymentStatus,
          advancePaymentAmount: d.paymentStatus === 'SENADO' ? Math.max(0, parseFloat(d.advancePaymentAmount) || 0) : 0,
          ownershipDeclared: d.ownershipDeclared !== false,
          clientSignatureBase64: stripSignatureDataUrlPrefix(d.clientSignatureBase64 || '')
        };
        state.orders.push(newOrder);
        saveState();
        scheduleOrderSync(newOrder, false);
        if (selectedPart) scheduleSparePartSync(selectedPart, false);
        ui.editingOrderId = null;
        ui.draftOrder = null;
        ui.selectedOrderId = newOrder.id;
        showToast(`Orden ${newOrder.orderCode} creada.`, 'success');
      } else {
        const existing = state.orders.find((o) => o.id === ui.editingOrderId);
        if (existing) {
          const changedPart = selectedPart && String(existing.usedSparePartId || '') !== String(selectedPart.id);
          if (changedPart && selectedPart.stockQuantity > 0) {
            selectedPart.stockQuantity -= 1;
            selectedPart.updatedAtMillis = now;
          }
          existing.clientName = d.clientName.trim();
          existing.clientPhone = d.clientPhone.trim();
          existing.deviceModel = d.deviceModel.trim();
          existing.reportedIssue = d.reportedIssue.trim();
          existing.estimatedDeliveryMillis = d.estimatedDeliveryMillis;
          existing.estimatedBudget = Math.max(0, parseFloat(d.estimatedBudget) || 0);
          existing.internalPartCost = Math.max(0, parseFloat(d.internalPartCost) || 0);
          existing.receptionCheck = { ...d.receptionCheck };
          existing.repairNotes = d.repairNotes.trim();
          existing.unlockPinOrPassword = d.unlockPinOrPassword.trim();
          existing.unlockPattern = [...d.unlockPattern];
          existing.usedSparePartId = selectedPart ? selectedPart.id : null;
          existing.usedSparePartName = selectedPart ? selectedPart.name : '';
          existing.labels = d.labels.map((l) => ({ ...l }));
          existing.paymentStatus = d.paymentStatus;
          existing.advancePaymentAmount =
            d.paymentStatus === 'SENADO' ? Math.max(0, parseFloat(d.advancePaymentAmount) || 0) : 0;
          existing.ownershipDeclared = d.ownershipDeclared !== false;
          existing.clientSignatureBase64 = stripSignatureDataUrlPrefix(d.clientSignatureBase64 || '');
          existing.updatedAtMillis = now;
          saveState();
          scheduleOrderSync(existing, false);
          if (changedPart && selectedPart) scheduleSparePartSync(selectedPart, false);
          ui.editingOrderId = null;
          ui.draftOrder = null;
          ui.selectedOrderId = existing.id;
          showToast('Orden actualizada.', 'success');
        }
      }
      render();
    });
  }

  // ==================== Screen: Order Detail ====================
  function renderOrderDetail(container) {
    const order = state.orders.find((o) => o.id === ui.selectedOrderId);
    if (!order) {
      ui.selectedOrderId = null;
      renderOrdersDashboard(container);
      return;
    }

    const st = ORDER_STATUSES.find((s) => s.key === order.status) || ORDER_STATUSES[0];
    const pay = PAYMENT_STATUSES.find((p) => p.key === order.paymentStatus) || PAYMENT_STATUSES[0];
    const cur = state.settings.currency;
    const payMetrics = computePaymentMetrics(order);
    const netProfit = (Number(order.estimatedBudget) || 0) - (Number(order.internalPartCost) || 0);
    const warranty =
      order.status === 'ENTREGADO'
        ? evaluateWarranty(order.deliveredAtMillis || order.updatedAtMillis || order.createdAtMillis)
        : null;
    const detectedGuideId = window.detectDiagnosticCategory ? window.detectDiagnosticCategory(order.reportedIssue) : 'NO_POWER';
    const detectedGuide = (window.TALLERFIX_DIAGNOSTIC_GUIDES || []).find((g) => g.id === detectedGuideId);

    container.innerHTML = `
      <div class="stack">
        <div class="card-header-row">
          <button type="button" class="btn btn-outline btn-compact" id="detail-back-btn">← Volver a órdenes</button>
          <div style="display:flex;gap:8px;">
            <button type="button" class="btn btn-outline-primary btn-compact" id="detail-edit-btn">✏️ Editar</button>
            <button type="button" class="btn btn-outline-danger btn-compact" id="detail-delete-btn">🗑️ Eliminar</button>
          </div>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
              <span class="badge badge-code">${escapeHtml(order.orderCode)}</span>
              <span class="badge ${st.badgeClass}">${st.label}</span>
              <span class="badge ${pay.badgeClass}">${pay.label}</span>
            </div>
            <span class="muted">Ingreso: ${formatDateTime(order.createdAtMillis)}</span>
          </div>

          ${
            order.labels && order.labels.length
              ? `<div class="chip-row">${order.labels.map((l) => `<span class="tag-pill tag-${l.colorOption || 'BLUE'}">${escapeHtml(l.name)}</span>`).join('')}</div>`
              : ''
          }

          <div class="grid-2">
            <div><span class="meta-item-label">Cliente</span><div class="meta-item-value">${escapeHtml(order.clientName)}</div></div>
            <div><span class="meta-item-label">WhatsApp / Teléfono</span><div class="meta-item-value">${escapeHtml(order.clientPhone)}</div></div>
            <div><span class="meta-item-label">Equipo</span><div class="meta-item-value">${escapeHtml(order.deviceModel)}</div></div>
            <div><span class="meta-item-label">Entrega estimada</span><div class="meta-item-value">${formatDate(order.estimatedDeliveryMillis)}</div></div>
          </div>

          <div class="card-subtle">
            <div class="meta-item-label">Falla reportada</div>
            <div style="font-weight:700;margin-top:3px;">${escapeHtml(order.reportedIssue)}</div>
          </div>

          ${
            order.ownershipDeclared === false
              ? `<div class="frp-alert-24h">⚠️ Cliente indicó que no recuerda claves Google / iCloud o titularidad pendiente de validar.</div>`
              : ''
          }

          <button type="button" class="btn btn-primary btn-full" id="detail-open-guide-btn">
            💡 Guía de Diagnóstico y Solución (${escapeHtml(detectedGuide ? detectedGuide.shortTitle : 'Ver guía')})
          </button>
          <button type="button" class="btn btn-outline-primary btn-full" id="detail-open-ai-assistant-btn">
            🧠 Asistente Técnico IA y Presupuesto WhatsApp
          </button>

          <div class="profit-box">
            <div class="card-header-row">
              <strong>Precio cobrado: ${formatCurrency(order.estimatedBudget, cur)}</strong>
              <strong class="mono">Saldo restante: ${formatCurrency(payMetrics.remaining, cur)}</strong>
            </div>
            <div class="muted" style="color:#065F46;margin-top:4px;">
              Costo repuesto: ${formatCurrency(order.internalPartCost, cur)} · Ganancia neta: ${formatCurrency(netProfit, cur)}
              ${order.paymentStatus === 'SENADO' ? ` · Seña: ${formatCurrency(payMetrics.advance, cur)}` : ''}
            </div>
          </div>

          ${
            warranty
              ? `<div class="badge ${warranty.active ? 'badge-warranty-ok' : 'badge-warranty-exp'}" style="padding:10px 14px;border-radius:12px;">
                   ${
                     warranty.active
                       ? `🛡️ Garantía vigente (30 días): quedan ${warranty.remainingDays} días (vence ${formatDate(warranty.expiresAtMillis)})`
                       : `⚠️ Garantía vencida hace ${warranty.daysExpired} días (venció ${formatDate(warranty.expiresAtMillis)})`
                   }
                 </div>`
              : ''
          }

          <div class="grid-2">
            <button type="button" class="btn btn-outline-primary" id="detail-pick-tarifario-btn">📋 Elegir del Tarifario</button>
            <button type="button" class="btn btn-outline" id="detail-print-label-btn">🏷️ Etiqueta / Imprimir</button>
          </div>
          <button type="button" class="btn btn-outline-primary btn-full" id="detail-new-for-client-btn">👤 Nueva orden para este cliente ${canCreateNewOrder(state.orders, vipLicense, Date.now(), testerBetaMode) ? '' : '<span class="badge-pro" style="margin-left:4px;">PRO</span>'}</button>
        </div>

        <div class="card stack">
          <h3 class="section-title">Estado de la Orden y WhatsApp</h3>
          <div class="chip-row">
            ${ORDER_STATUSES.map(
              (s) =>
                `<button type="button" class="filter-chip ${order.status === s.key ? 'active' : ''}" data-change-status="${s.key}">${s.label}</button>`
            ).join('')}
          </div>

          <div class="card-subtle stack">
            <div class="meta-item-label">Vista previa del mensaje según estado:</div>
            <div style="font-size:0.86rem;">${escapeHtml(buildStatusWhatsAppMessage(order, cur))}</div>
            <button type="button" class="btn btn-whatsapp btn-full" id="detail-wa-status-btn">
              💬 Notificar estado por WhatsApp
            </button>
          </div>

          <button type="button" class="btn btn-whatsapp btn-full" id="detail-wa-receipt-btn">
            🧾 Enviar comprobante completo por WhatsApp
          </button>

          <div class="tracking-link-box">
            <div class="meta-item-label">🔍 Link de seguimiento para el cliente (Modo Mostrador)</div>
            <div class="mono" style="font-size:0.75rem;word-break:break-all;color:var(--primary-hover);">${escapeHtml(buildTrackingUrl(order.orderCode))}</div>
            <div class="grid-2">
              <button type="button" class="btn btn-outline-primary btn-compact" id="detail-copy-track-btn">📋 Copiar link</button>
              <button type="button" class="btn btn-whatsapp btn-compact" id="detail-wa-track-btn">💬 Enviar link</button>
            </div>
          </div>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <div>
              <h3 class="section-title">Firma Digital del Cliente</h3>
              <div class="muted" style="font-size:0.8rem;">Se incrusta en el comprobante PDF de conformidad.</div>
            </div>
            <span class="badge ${order.clientSignatureBase64 ? 'badge-listo' : 'badge-recibido'}">${order.clientSignatureBase64 ? 'Firmada ✓' : 'Pendiente'}</span>
          </div>
          <div class="signature-preview-box">
            ${
              order.clientSignatureBase64
                ? `<img src="${escapeHtml(toSignatureDataUrl(order.clientSignatureBase64))}" alt="Firma del cliente" />`
                : `<span class="muted">Aún no hay firma registrada en esta orden</span>`
            }
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline-primary" id="detail-sign-btn" style="flex:1;">
              ✍️ ${order.clientSignatureBase64 ? 'Actualizar firma' : 'Firmar en pantalla'}
            </button>
            ${
              order.clientSignatureBase64
                ? `<button type="button" class="btn btn-outline-danger btn-compact" id="detail-clear-sign-btn">🗑️ Quitar firma</button>`
                : ''
            }
          </div>
        </div>

        <div class="card stack">
          <h3 class="section-title">Estado de Pago</h3>
          <div class="chip-row">
            ${PAYMENT_STATUSES.map(
              (ps) =>
                `<button type="button" class="filter-chip ${order.paymentStatus === ps.key ? 'active' : ''}" data-detail-pay="${ps.key}">${ps.label}</button>`
            ).join('')}
          </div>
          <div id="detail-advance-row" style="display:${order.paymentStatus === 'SENADO' ? 'flex' : 'none'};gap:8px;align-items:flex-end;">
            <div class="form-group" style="flex:1;">
              <label class="form-label" for="detail-advance-input">Seña adelantada (${cur})</label>
              <input id="detail-advance-input" class="input" type="number" step="0.01" min="0" value="${escapeHtml(order.advancePaymentAmount || '')}" />
            </div>
            <button type="button" class="btn btn-primary" id="detail-save-advance-btn">Guardar seña</button>
          </div>
        </div>

        <div class="card stack">
          <h3 class="section-title">Trabajo Realizado y Etiquetas</h3>
          <div class="form-group">
            <textarea id="detail-repair-notes" class="textarea" placeholder="Detalle de piezas cambiadas, limpieza o pruebas...">${escapeHtml(order.repairNotes)}</textarea>
          </div>
          <button type="button" class="btn btn-outline-primary btn-compact" id="detail-save-notes-btn">💾 Guardar notas</button>

          <div class="chip-row">
            ${state.workshopTags
              .map((tag) => {
                const active = (order.labels || []).some((l) => l.name.toLowerCase() === tag.name.toLowerCase());
                return `<button type="button" class="filter-chip ${active ? 'active' : ''}" data-detail-tag="${escapeHtml(tag.name)}" data-detail-tag-color="${tag.colorOption}">${escapeHtml(tag.name)}</button>`;
              })
              .join('')}
            <button type="button" class="filter-chip" id="detail-add-tag-btn">+ Nueva etiqueta</button>
          </div>
        </div>

        <div class="card stack">
          <h3 class="section-title">Acceso y Checklist de Recepción</h3>
          <div class="grid-2">
            <div>
              <div class="meta-item-label">PIN / Contraseña</div>
              <div class="meta-item-value mono" style="margin-bottom:10px;">${escapeHtml(order.unlockPinOrPassword || 'No registrado')}</div>
              <div class="checklist-grid">
                ${CHECK_ITEMS.map((item) => {
                  const val = (order.receptionCheck && order.receptionCheck[item.key]) || 'SIN_PROBAR';
                  const icon = val === 'FUNCIONA' ? '✅' : val === 'NO_FUNCIONA' ? '❌' : '⚪';
                  return `<div class="check-tile state-${val}" style="cursor:default;"><span>${item.label}</span><span>${icon}</span></div>`;
                }).join('')}
              </div>
            </div>
            <div>
              <div class="meta-item-label" style="text-align:center;margin-bottom:6px;">Patrón de desbloqueo</div>
              ${renderPatternHtml(order.unlockPattern || [], 'detail-pattern', true)}
            </div>
          </div>
        </div>
      </div>
    `;

    document.getElementById('detail-back-btn').addEventListener('click', () => {
      ui.selectedOrderId = null;
      render();
    });
    document.getElementById('detail-edit-btn').addEventListener('click', () => startEditOrder(order));
    document.getElementById('detail-delete-btn').addEventListener('click', () => {
      openModal(
        `Eliminar ${order.orderCode}`,
        `<p>¿Seguro que deseas eliminar la orden de <strong>${escapeHtml(order.clientName)}</strong>? Esta acción no se puede deshacer.</p>
         <div class="grid-2" style="margin-top:16px;">
           <button type="button" class="btn btn-outline" id="confirm-cancel">Cancelar</button>
           <button type="button" class="btn btn-danger" id="confirm-delete">Eliminar</button>
         </div>`,
        () => {
          document.getElementById('confirm-cancel').addEventListener('click', closeModal);
          document.getElementById('confirm-delete').addEventListener('click', () => {
            const deletedSnapshot = { ...order };
            state.orders = state.orders.filter((o) => o.id !== order.id);
            saveState();
            scheduleOrderSync(deletedSnapshot, true);
            closeModal();
            ui.selectedOrderId = null;
            showToast('Orden eliminada.');
            render();
          });
        }
      );
    });

    document.getElementById('detail-open-guide-btn').addEventListener('click', () => {
      ui.activeGuideId = detectedGuideId;
      ui.guidesSubTab = 'diagnostics';
      ui.frpWhatsappPhone = order.clientPhone || '';
      ui.frpClientName = order.clientName || '';
      ui.frpDeviceModel = order.deviceModel || '';
      ui.activeTab = 'guides';
      ui.selectedOrderId = null;
      render();
    });

    const openAiAssistantBtn = document.getElementById('detail-open-ai-assistant-btn');
    if (openAiAssistantBtn) {
      openAiAssistantBtn.addEventListener('click', () => {
        ui.guidesSubTab = 'ai_assistant';
        ui.aiChatDevice = order.deviceModel || '';
        ui.aiChatIssue = order.reportedIssue || '';
        ui.aiWaClient = order.clientName || '';
        ui.aiWaPhone = order.clientPhone || '';
        ui.aiWaDevice = order.deviceModel || '';
        ui.aiWaRepair = order.reportedIssue || '';
        ui.aiWaPart = order.usedSparePartName || '';
        ui.aiWaPrice = Number(order.estimatedBudget) > 0 ? formatCurrency(order.estimatedBudget, cur) : '';
        ui.aiWaDraft = '';
        ui.aiWaError = '';
        ui.activeTab = 'guides';
        ui.selectedOrderId = null;
        render();
      });
    }

    const detailPickTarifarioBtn = document.getElementById('detail-pick-tarifario-btn');
    if (detailPickTarifarioBtn) {
      detailPickTarifarioBtn.addEventListener('click', () => {
        openTarifarioPickerModal((item) => {
          order.estimatedBudget = Math.max(0, Number(item.price) || 0);
          const noteLine = `Servicio tarifado: ${item.name} (${formatCurrency(order.estimatedBudget, cur)})`;
          const curNotes = String(order.repairNotes || '').trim();
          if (!curNotes) {
            order.repairNotes = noteLine;
          } else if (!curNotes.toLowerCase().includes(item.name.toLowerCase())) {
            order.repairNotes = `${curNotes}\n${noteLine}`;
          }
          order.updatedAtMillis = Date.now();
          saveState();
          scheduleOrderSync(order, false);
          showToast(`Presupuesto actualizado: ${item.name}`, 'success');
          render();
        });
      });
    }

    document.getElementById('detail-new-for-client-btn').addEventListener('click', () => startNewOrder(order));

    document.getElementById('detail-print-label-btn').addEventListener('click', () => {
      const printArea = document.getElementById('print-area');
      const sigDataUrl = toSignatureDataUrl(order.clientSignatureBase64);
      const signDateStr = formatDateTime(order.deliveredAtMillis || order.updatedAtMillis || order.createdAtMillis);
      printArea.innerHTML = `
        <div style="border:2px solid #000;padding:16px;max-width:340px;font-family:sans-serif;">
          <h2 style="margin:0 0 6px;">${escapeHtml(state.settings.workshopName)} · ${escapeHtml(order.orderCode)}</h2>
          <p style="margin:4px 0;"><strong>Cliente:</strong> ${escapeHtml(order.clientName)} (${escapeHtml(order.clientPhone)})</p>
          <p style="margin:4px 0;"><strong>Equipo:</strong> ${escapeHtml(order.deviceModel)}</p>
          <p style="margin:4px 0;"><strong>Falla:</strong> ${escapeHtml(order.reportedIssue)}</p>
          <p style="margin:4px 0;"><strong>Entrega:</strong> ${formatDate(order.estimatedDeliveryMillis)}</p>
          <p style="margin:4px 0;"><strong>PIN:</strong> ${escapeHtml(order.unlockPinOrPassword || '-')}</p>
          <p style="margin:4px 0;"><strong>Total:</strong> ${formatCurrency(order.estimatedBudget, cur)} | <strong>Saldo:</strong> ${formatCurrency(payMetrics.remaining, cur)}</p>
          <hr/>
          <small style="display:block;margin-bottom:6px;">${WARRANTY_TEXT}</small>
          <small style="display:block;margin-bottom:8px;">${OWNERSHIP_FRP_DISCLAIMER_TEXT}</small>
          <div style="border-top:1px solid #000;padding-top:8px;margin-top:8px;">
            <strong style="font-size:11px;display:block;margin-bottom:4px;">CONFORMIDAD Y FIRMA DEL CLIENTE</strong>
            ${
              sigDataUrl
                ? `<div style="border:1px solid #999;padding:6px;text-align:center;background:#fff;">
                     <img src="${escapeHtml(sigDataUrl)}" alt="Firma del cliente" style="max-width:100%;max-height:74px;object-fit:contain;" />
                   </div>
                   <small style="display:block;margin-top:4px;">Firmante: ${escapeHtml(order.clientName)} · ${escapeHtml(signDateStr)}</small>`
                : `<div style="height:44px;border-bottom:1px solid #000;margin-bottom:4px;"></div>
                   <small style="display:block;">Firma y aclaración (${escapeHtml(order.clientName)})</small>`
            }
          </div>
        </div>
      `;
      window.print();
    });

    function applyOrderStatusChange(nextStatus) {
      const now = Date.now();
      order.status = nextStatus;
      order.updatedAtMillis = now;
      if (nextStatus === 'ENTREGADO') {
        if (!order.deliveredAtMillis) order.deliveredAtMillis = now;
      } else {
        order.deliveredAtMillis = null;
      }
      saveState();
      scheduleOrderSync(order, false);
      showToast('Estado actualizado.', 'success');
      render();
    }

    container.querySelectorAll('[data-change-status]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const nextStatus = btn.getAttribute('data-change-status');
        if (nextStatus === 'ENTREGADO' && !order.clientSignatureBase64 && order.status !== 'ENTREGADO') {
          openModal(
            'Confirmar entrega con firma',
            `<div class="stack">
               <p class="muted" style="margin:0;">Esta orden aún no tiene la firma de conformidad del cliente. ¿Quieres capturarla ahora antes de marcar como Entregado?</p>
               <button type="button" class="btn btn-primary btn-full" id="deliv-sign-now-btn">✍️ Capturar firma y marcar Entregado</button>
               <button type="button" class="btn btn-outline-primary btn-full" id="deliv-without-sign-btn">Marcar Entregado sin firma</button>
               <button type="button" class="btn btn-outline btn-full" id="deliv-cancel-btn">Cancelar</button>
             </div>`,
            () => {
              document.getElementById('deliv-sign-now-btn').addEventListener('click', () => {
                openSignaturePadModal((base64) => {
                  order.clientSignatureBase64 = stripSignatureDataUrlPrefix(base64);
                  applyOrderStatusChange('ENTREGADO');
                });
              });
              document.getElementById('deliv-without-sign-btn').addEventListener('click', () => {
                closeModal();
                applyOrderStatusChange('ENTREGADO');
              });
              document.getElementById('deliv-cancel-btn').addEventListener('click', closeModal);
            }
          );
          return;
        }
        applyOrderStatusChange(nextStatus);
      });
    });

    document.getElementById('detail-wa-status-btn').addEventListener('click', () => {
      openWhatsApp(order.clientPhone, buildStatusWhatsAppMessage(order, cur));
    });
    document.getElementById('detail-wa-receipt-btn').addEventListener('click', () => {
      openWhatsApp(order.clientPhone, buildReceiptWhatsAppMessage(order, state.settings.workshopName, cur));
    });

    const copyTrackBtn = document.getElementById('detail-copy-track-btn');
    if (copyTrackBtn) {
      copyTrackBtn.addEventListener('click', async () => {
        const url = buildTrackingUrl(order.orderCode);
        try {
          if (navigator.clipboard && navigator.clipboard.writeText) {
            await navigator.clipboard.writeText(url);
          } else {
            const ta = document.createElement('textarea');
            ta.value = url;
            document.body.appendChild(ta);
            ta.select();
            document.execCommand('copy');
            ta.remove();
          }
          showToast('Link de seguimiento copiado ✓', 'success');
        } catch (_e) {
          showToast('Copia este link: ' + url);
        }
      });
    }

    const waTrackBtn = document.getElementById('detail-wa-track-btn');
    if (waTrackBtn) {
      waTrackBtn.addEventListener('click', () => {
        const url = buildTrackingUrl(order.orderCode);
        const msg = buildTrackingLinkWhatsAppMessage(order, url, state.settings.workshopName);
        openWhatsApp(order.clientPhone, msg);
      });
    }

    const detailSignBtn = document.getElementById('detail-sign-btn');
    if (detailSignBtn) {
      detailSignBtn.addEventListener('click', () => {
        openSignaturePadModal((base64) => {
          order.clientSignatureBase64 = stripSignatureDataUrlPrefix(base64);
          order.updatedAtMillis = Date.now();
          saveState();
          scheduleOrderSync(order, false);
          showToast('Firma guardada ✓', 'success');
          render();
        });
      });
    }

    const detailClearSignBtn = document.getElementById('detail-clear-sign-btn');
    if (detailClearSignBtn) {
      detailClearSignBtn.addEventListener('click', () => {
        order.clientSignatureBase64 = '';
        order.updatedAtMillis = Date.now();
        saveState();
        scheduleOrderSync(order, false);
        showToast('Firma eliminada.');
        render();
      });
    }

    container.querySelectorAll('[data-detail-pay]').forEach((btn) => {
      btn.addEventListener('click', () => {
        order.paymentStatus = btn.getAttribute('data-detail-pay');
        order.updatedAtMillis = Date.now();
        saveState();
        scheduleOrderSync(order, false);
        render();
      });
    });

    const saveAdvBtn = document.getElementById('detail-save-advance-btn');
    if (saveAdvBtn) {
      saveAdvBtn.addEventListener('click', () => {
        order.advancePaymentAmount = Math.max(0, parseFloat(document.getElementById('detail-advance-input').value) || 0);
        order.updatedAtMillis = Date.now();
        saveState();
        scheduleOrderSync(order, false);
        showToast('Seña actualizada.', 'success');
        render();
      });
    }

    document.getElementById('detail-save-notes-btn').addEventListener('click', () => {
      order.repairNotes = document.getElementById('detail-repair-notes').value.trim();
      order.updatedAtMillis = Date.now();
      saveState();
      scheduleOrderSync(order, false);
      showToast('Notas guardadas.', 'success');
    });

    container.querySelectorAll('[data-detail-tag]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const name = btn.getAttribute('data-detail-tag');
        const colorOption = btn.getAttribute('data-detail-tag-color');
        if (!Array.isArray(order.labels)) order.labels = [];
        const idx = order.labels.findIndex((l) => l.name.toLowerCase() === name.toLowerCase());
        if (idx >= 0) order.labels.splice(idx, 1);
        else order.labels.push({ name, colorOption });
        order.updatedAtMillis = Date.now();
        saveState();
        scheduleOrderSync(order, false);
        render();
      });
    });

    document.getElementById('detail-add-tag-btn').addEventListener('click', () => {
      openModal(
        'Nueva etiqueta personalizada',
        `<form id="new-tag-form" class="stack">
          <div class="form-group">
            <label class="form-label" for="tag-name-in">Nombre</label>
            <input id="tag-name-in" class="input" required placeholder="Ej. Prioridad" />
          </div>
          <div class="form-group">
            <label class="form-label" for="tag-color-in">Color</label>
            <select id="tag-color-in" class="select">
              ${TAG_COLOR_OPTIONS.map((c) => `<option value="${c.key}">${c.label}</option>`).join('')}
            </select>
          </div>
          <button type="submit" class="btn btn-primary">Crear etiqueta</button>
        </form>`,
        () => {
          document.getElementById('new-tag-form').addEventListener('submit', (e) => {
            e.preventDefault();
            const name = document.getElementById('tag-name-in').value.trim();
            const colorOption = document.getElementById('tag-color-in').value;
            if (!name) return;
            if (!state.workshopTags.some((t) => t.name.toLowerCase() === name.toLowerCase())) {
              state.workshopTags.push({ id: Date.now(), name, colorOption, createdAtMillis: Date.now() });
            }
            if (!Array.isArray(order.labels)) order.labels = [];
            if (!order.labels.some((l) => l.name.toLowerCase() === name.toLowerCase())) {
              order.labels.push({ name, colorOption });
              order.updatedAtMillis = Date.now();
            }
            saveState();
            scheduleOrderSync(order, false);
            closeModal();
            render();
          });
        }
      );
    });
  }

  // ==================== Tarifario Picker & Screen: Inventory / Tarifario / Web Comparator ====================
  function openTarifarioPickerModal(onPick) {
    const cur = state.settings.currency;
    let pickerSearch = '';

    function renderPickerBody(bodyEl) {
      const q = pickerSearch.trim().toLowerCase();
      const items = (state.tarifario || []).filter(
        (it) => !q || it.name.toLowerCase().includes(q) || it.category.toLowerCase().includes(q)
      );
      bodyEl.innerHTML = `
        <div class="stack">
          <input type="search" id="tarifario-picker-search" class="input" placeholder="Buscar servicio (ej. pin, módulo, batería...)" value="${escapeHtml(pickerSearch)}" />
          ${
            items.length === 0
              ? '<div class="muted" style="text-align:center;padding:18px 0;">No hay servicios que coincidan con tu búsqueda.</div>'
              : `<div class="stack" style="gap:8px;max-height:360px;overflow-y:auto;">
                   ${items
                     .map(
                       (it) => `
                     <button type="button" class="autocomplete-item" data-pick-tarifario-id="${it.id}">
                       <div style="text-align:left;">
                         <div style="font-weight:800;color:var(--ink);">${escapeHtml(it.name)}</div>
                         <div class="muted" style="font-size:0.78rem;">${escapeHtml(it.category)}</div>
                       </div>
                       <strong class="tarifario-price mono">${formatCurrency(it.price, cur)}</strong>
                     </button>
                   `
                     )
                     .join('')}
                 </div>`
          }
          <button type="button" class="btn btn-outline" id="tarifario-picker-close">Cerrar</button>
        </div>
      `;

      const searchEl = document.getElementById('tarifario-picker-search');
      if (searchEl) {
        searchEl.addEventListener('input', (e) => {
          pickerSearch = e.target.value;
          const pos = e.target.selectionStart;
          renderPickerBody(bodyEl);
          const ref = document.getElementById('tarifario-picker-search');
          if (ref) {
            ref.focus();
            if (pos != null) ref.setSelectionRange(pos, pos);
          }
        });
      }

      const closeBtn = document.getElementById('tarifario-picker-close');
      if (closeBtn) closeBtn.addEventListener('click', closeModal);

      bodyEl.querySelectorAll('[data-pick-tarifario-id]').forEach((btn) => {
        btn.addEventListener('click', () => {
          const id = Number(btn.getAttribute('data-pick-tarifario-id'));
          const picked = (state.tarifario || []).find((x) => x.id === id);
          closeModal();
          if (picked && typeof onPick === 'function') onPick(picked);
        });
      });
    }

    openModal('Elegir servicio del Tarifario', '<div id="tarifario-picker-shell"></div>', (bodyEl) => {
      renderPickerBody(bodyEl);
    });
  }

  function renderInventory(container) {
    const q = ui.inventorySearch.trim().toLowerCase();
    const cur = state.settings.currency;
    const vipActive = hasProAccess(vipLicense);
    const filtered = [...state.spareParts]
      .filter((p) => !q || p.name.toLowerCase().includes(q) || p.compatibleModel.toLowerCase().includes(q))
      .sort((a, b) => a.stockQuantity - b.stockQuantity || a.name.localeCompare(b.name));

    const tq = ui.tarifarioSearch.trim().toLowerCase();
    const tarifarioList = Array.isArray(state.tarifario) ? state.tarifario : [];
    const filteredTarifario = [...tarifarioList]
      .filter((t) => !tq || t.name.toLowerCase().includes(tq) || t.category.toLowerCase().includes(tq))
      .sort((a, b) => a.category.localeCompare(b.category) || a.name.localeCompare(b.name));

    const lowCount = state.spareParts.filter((p) => p.stockQuantity <= 1).length;
    const compQuery = ui.comparatorQuery.trim();

    container.innerHTML = `
      <div class="stack">
        <div class="segmented" style="width:100%;display:grid;grid-template-columns:1fr 1fr 1fr;">
          <button type="button" class="segmented-btn ${ui.inventorySubTab === 'stock' ? 'active' : ''}" data-inv-tab="stock">📦 Stock Local (${state.spareParts.length})</button>
          <button type="button" class="segmented-btn ${ui.inventorySubTab === 'tarifario' ? 'active' : ''}" data-inv-tab="tarifario">💲 Tarifario (${tarifarioList.length})</button>
          <button type="button" class="segmented-btn ${ui.inventorySubTab === 'comparator' ? 'active' : ''}" data-inv-tab="comparator" style="display:inline-flex;align-items:center;justify-content:center;gap:6px;">
            🔎 Comparador Web ${!vipActive ? '<span class="badge-pro">PRO</span>' : ''}
          </button>
        </div>

        ${
          ui.inventorySubTab === 'comparator'
            ? !vipActive
              ? `
            <div class="pro-lock-card">
              <div class="pro-lock-icon">🔎</div>
              <span class="badge-pro">Función TallerFix PRO</span>
              <h2 class="section-title" style="margin:0;">Comparador Web de Repuestos</h2>
              <p class="muted" style="max-width:460px;margin:0;">
                Busca y compara módulos, baterías y pines en múltiples proveedores web (World Cell, Sara Cell, Premium Cell y MercadoLibre) con TallerFix PRO.
              </p>
              <button type="button" class="btn btn-vip-gold" id="inv-unlock-comparator-btn">👑 Desbloquear con TallerFix PRO / VIP</button>
            </div>
          `
              : `
            <div class="card stack">
              <div>
                <div class="section-title">Comparador Web de Repuestos</div>
                <div class="muted">Escribe el modelo o repuesto para buscar rápidamente en tus proveedores web.</div>
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <input type="search" id="comp-query-input" class="input" style="flex:1;min-width:220px;" placeholder="Ej. Módulo Samsung A54 OLED..." value="${escapeHtml(ui.comparatorQuery)}" />
                <button type="button" class="btn btn-primary" id="comp-open-all-btn">🔎 Buscar</button>
              </div>
            </div>
            <div class="grid-2">
              ${DEFAULT_WEB_SUPPLIERS.map(
                (sup) => `
                <div class="card stack">
                  <div class="card-header-row">
                    <div>
                      <div style="font-weight:800;">${escapeHtml(sup.name)}</div>
                      <div class="muted">${escapeHtml(sup.tag)}</div>
                    </div>
                    <span class="badge badge-diagnostico">Web</span>
                  </div>
                  <a href="${escapeHtml(buildSupplierSearchUrl(sup.urlTemplate, compQuery || 'módulo celular'))}" target="_blank" rel="noopener noreferrer" class="btn btn-outline-primary btn-full">
                    🌐 Buscar "${escapeHtml(compQuery || 'repuestos')}"
                  </a>
                </div>
              `
              ).join('')}
            </div>
          `
            : ui.inventorySubTab === 'tarifario'
              ? `
            <div class="card stack">
              <div class="card-header-row">
                <div>
                  <div class="section-title">Tarifario / Lista de Precios (${tarifarioList.length})</div>
                  <div class="muted">Precios de referencia modificables para mano de obra y reparaciones.</div>
                </div>
                ${vipActive ? '<span class="badge badge-listo">Sync VIP</span>' : '<span class="badge badge-recibido">Local</span>'}
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <button type="button" class="btn btn-primary" id="tarifario-add-btn" style="flex:1;">+ Nuevo servicio</button>
                <button type="button" class="btn btn-outline-primary" id="tarifario-bulk-btn" style="flex:1;">📈 Ajustar %</button>
              </div>
            </div>

            <input type="search" id="tarifario-search" class="input" placeholder="Buscar servicio o categoría (ej. Pantalla, Carga, Software...)" value="${escapeHtml(ui.tarifarioSearch)}" />

            ${
              filteredTarifario.length === 0
                ? `<div class="card" style="text-align:center;padding:28px;">
                     <div class="section-title">Sin servicios en el tarifario</div>
                     <p class="muted">Agrega tus precios de reparación para seleccionarlos directo al crear órdenes.</p>
                   </div>`
                : filteredTarifario
                    .map(
                      (item) => `
                    <div class="card">
                      <div class="card-header-row">
                        <div>
                          <div style="font-weight:800;font-size:1rem;">${escapeHtml(item.name)}</div>
                          <span class="tarifario-cat-badge">${escapeHtml(item.category)}</span>
                        </div>
                        <div class="tarifario-price mono">${formatCurrency(item.price, cur)}</div>
                      </div>
                      <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap;">
                        <button type="button" class="btn btn-outline-primary btn-compact" data-tarifario-edit="${item.id}">✏️ Editar</button>
                        <button type="button" class="btn btn-outline-danger btn-compact" data-tarifario-del="${item.id}">🗑️ Eliminar</button>
                      </div>
                    </div>
                  `
                    )
                    .join('')
            }
          `
              : `
        <div class="card card-header-row">
          <div>
            <div class="section-title">Stock de Repuestos (${state.spareParts.length})</div>
            <div class="muted">${lowCount > 0 ? `⚠️ ${lowCount} repuesto(s) con stock bajo (0 o 1 unidad)` : 'Todo el stock en buen nivel'}</div>
          </div>
          <button type="button" class="btn btn-primary" id="inv-add-btn">+ Agregar repuesto</button>
        </div>

        <input type="search" id="inv-search" class="input" placeholder="Buscar repuesto o modelo compatible..." value="${escapeHtml(ui.inventorySearch)}" />

        ${
          filtered.length === 0
            ? `<div class="card" style="text-align:center;padding:28px;">
                 <div class="section-title">Sin repuestos cargados</div>
                 <p class="muted">Agrega módulos, baterías o pines de carga para descontarlos automáticamente en tus órdenes.</p>
               </div>`
            : filtered
                .map((part) => {
                  const cardCls = part.stockQuantity <= 0 ? 'out-stock-card' : part.stockQuantity === 1 ? 'low-stock-card' : '';
                  const stockBadge =
                    part.stockQuantity <= 0
                      ? '<span class="badge badge-repuesto">Sin stock (0)</span>'
                      : part.stockQuantity === 1
                        ? '<span class="badge badge-reparacion">Stock bajo (1)</span>'
                        : `<span class="badge badge-listo">Stock: ${part.stockQuantity}</span>`;
                  return `
                  <div class="card ${cardCls}">
                    <div class="card-header-row">
                      <div>
                        <div style="font-weight:800;font-size:1rem;">${escapeHtml(part.name)}</div>
                        <div class="muted">Modelo: ${escapeHtml(part.compatibleModel || 'Universal')} · Costo: <strong class="mono">${formatCurrency(part.unitCost, cur)}</strong></div>
                      </div>
                      ${stockBadge}
                    </div>
                    <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap;">
                      <button type="button" class="btn btn-outline btn-compact" data-stock-dec="${part.id}">-1</button>
                      <button type="button" class="btn btn-outline btn-compact" data-stock-inc="${part.id}">+1</button>
                      <button type="button" class="btn btn-outline-primary btn-compact" data-part-edit="${part.id}">Editar</button>
                      <button type="button" class="btn btn-outline-danger btn-compact" data-part-del="${part.id}">Eliminar</button>
                    </div>
                  </div>
                `;
                })
                .join('')
        }
        `
        }
      </div>
    `;

    container.querySelectorAll('[data-inv-tab]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.inventorySubTab = b.getAttribute('data-inv-tab');
        render();
      })
    );

    if (ui.inventorySubTab === 'comparator') {
      const unlockBtn = document.getElementById('inv-unlock-comparator-btn');
      if (unlockBtn) {
        unlockBtn.addEventListener('click', () => openAccountVipModal('vip', 'Comparador Web de Repuestos'));
      }
      const compIn = document.getElementById('comp-query-input');
      if (compIn) {
        compIn.addEventListener('input', (e) => {
          ui.comparatorQuery = e.target.value;
          const pos = e.target.selectionStart;
          renderInventory(container);
          const ref = document.getElementById('comp-query-input');
          if (ref) {
            ref.focus();
            if (pos != null) ref.setSelectionRange(pos, pos);
          }
        });
      }
      const openAllBtn = document.getElementById('comp-open-all-btn');
      if (openAllBtn) {
        openAllBtn.addEventListener('click', () => {
          const target = buildSupplierSearchUrl(DEFAULT_WEB_SUPPLIERS[0].urlTemplate, ui.comparatorQuery || 'módulo celular');
          window.open(target, '_blank', 'noopener,noreferrer');
        });
      }
      return;
    }

    if (ui.inventorySubTab === 'tarifario') {
      const tarSearch = document.getElementById('tarifario-search');
      if (tarSearch) {
        tarSearch.addEventListener('input', (e) => {
          ui.tarifarioSearch = e.target.value;
          const pos = e.target.selectionStart;
          renderInventory(container);
          const ref = document.getElementById('tarifario-search');
          if (ref) {
            ref.focus();
            if (pos != null) ref.setSelectionRange(pos, pos);
          }
        });
      }

      function openTarifarioItemModal(existing) {
        openModal(
          existing ? 'Editar servicio del tarifario' : 'Nuevo servicio en tarifario',
          `<form id="tarifario-item-form" class="stack">
            <div class="form-group">
              <label class="form-label" for="ti-name">Nombre del servicio *</label>
              <input id="ti-name" class="input" required placeholder="Ej. Cambio de módulo OLED" value="${escapeHtml(existing ? existing.name : '')}" />
            </div>
            <div class="form-group">
              <label class="form-label" for="ti-category">Categoría</label>
              <select id="ti-category" class="select">
                ${TARIFARIO_CATEGORIES.map(
                  (c) => `<option value="${escapeHtml(c)}" ${(existing ? existing.category : 'General') === c ? 'selected' : ''}>${escapeHtml(c)}</option>`
                ).join('')}
              </select>
            </div>
            <div class="form-group">
              <label class="form-label" for="ti-price">Precio sugerido (${cur}) *</label>
              <input id="ti-price" class="input" type="number" step="0.01" min="0" required placeholder="0.00" value="${existing ? existing.price : ''}" />
            </div>
            <button type="submit" class="btn btn-primary btn-full">Guardar servicio</button>
          </form>`,
          () => {
            document.getElementById('tarifario-item-form').addEventListener('submit', (e) => {
              e.preventDefault();
              const name = document.getElementById('ti-name').value.trim();
              const category = document.getElementById('ti-category').value || 'General';
              const price = Math.max(0, parseFloat(document.getElementById('ti-price').value) || 0);
              if (!name) return;
              const now = Date.now();
              if (!Array.isArray(state.tarifario)) state.tarifario = [];
              if (existing) {
                const prevSnapshot = { ...existing };
                const keyChanged =
                  tarifarioSyncKey(existing.name, existing.category) !== tarifarioSyncKey(name, category);
                existing.name = name;
                existing.category = category;
                existing.price = price;
                existing.updatedAtMillis = now;
                saveState();
                if (keyChanged) scheduleTarifarioSync(prevSnapshot, true);
                scheduleTarifarioSync(existing, false);
              } else {
                const newItem = { id: now, name, category, price, updatedAtMillis: now };
                state.tarifario.push(newItem);
                saveState();
                scheduleTarifarioSync(newItem, false);
              }
              closeModal();
              showToast('Servicio guardado en tarifario.', 'success');
              render();
            });
          }
        );
      }

      function openTarifarioBulkPercentModal() {
        const sampleBase = tarifarioList.length > 0 ? tarifarioList[0].price : 15000;
        openModal(
          'Ajustar precios por porcentaje',
          `<form id="tarifario-bulk-form" class="stack">
            <p class="muted" style="margin:0;">
              Aplica un aumento (+) o descuento (-) porcentual a todos los servicios del tarifario (${tarifarioList.length}).
            </p>
            <div class="form-group">
              <label class="form-label" for="tb-percent">Porcentaje (+X o -X)</label>
              <input id="tb-percent" class="input mono" type="number" step="0.1" value="15" required placeholder="Ej. 15 o -10" />
            </div>
            <label class="admin-toggle-row" for="tb-round-hundreds">
              <div>
                <div style="font-weight:800;font-size:0.9rem;">Redondear a centenas</div>
                <div class="muted" style="font-size:0.78rem;">Ej. ${formatCurrency(18430, cur)} → ${formatCurrency(18400, cur)}</div>
              </div>
              <input type="checkbox" id="tb-round-hundreds" checked />
            </label>
            <div class="card-subtle muted" id="tb-preview-box">
              Ejemplo (${formatCurrency(sampleBase, cur)}): <strong class="mono">${formatCurrency(applyTarifarioPercentage(sampleBase, 15, true), cur)}</strong>
            </div>
            <button type="submit" class="btn btn-primary btn-full">Aplicar ajuste a todo el tarifario</button>
          </form>`,
          () => {
            const pctIn = document.getElementById('tb-percent');
            const roundCb = document.getElementById('tb-round-hundreds');
            const prevBox = document.getElementById('tb-preview-box');
            const updatePreview = () => {
              const pct = parseFloat(pctIn ? pctIn.value : 0) || 0;
              const round = Boolean(roundCb && roundCb.checked);
              if (prevBox) {
                prevBox.innerHTML = `Ejemplo (${formatCurrency(sampleBase, cur)}): <strong class="mono">${formatCurrency(applyTarifarioPercentage(sampleBase, pct, round), cur)}</strong>`;
              }
            };
            if (pctIn) pctIn.addEventListener('input', updatePreview);
            if (roundCb) roundCb.addEventListener('change', updatePreview);

            document.getElementById('tarifario-bulk-form').addEventListener('submit', (e) => {
              e.preventDefault();
              const pct = parseFloat(pctIn ? pctIn.value : 0) || 0;
              const round = Boolean(roundCb && roundCb.checked);
              const now = Date.now();
              state.tarifario = applyBulkTarifarioPercentage(state.tarifario, pct, round, now);
              saveState();
              state.tarifario.forEach((item) => scheduleTarifarioSync(item, false));
              closeModal();
              showToast(`Tarifario ajustado (${pct >= 0 ? '+' : ''}${pct}%).`, 'success');
              render();
            });
          }
        );
      }

      const addTarBtn = document.getElementById('tarifario-add-btn');
      if (addTarBtn) addTarBtn.addEventListener('click', () => openTarifarioItemModal(null));
      const bulkBtn = document.getElementById('tarifario-bulk-btn');
      if (bulkBtn) bulkBtn.addEventListener('click', openTarifarioBulkPercentModal);

      container.querySelectorAll('[data-tarifario-edit]').forEach((b) =>
        b.addEventListener('click', () => {
          const item = (state.tarifario || []).find((x) => x.id === Number(b.getAttribute('data-tarifario-edit')));
          if (item) openTarifarioItemModal(item);
        })
      );
      container.querySelectorAll('[data-tarifario-del]').forEach((b) =>
        b.addEventListener('click', () => {
          const id = Number(b.getAttribute('data-tarifario-del'));
          const deletedItem = (state.tarifario || []).find((x) => x.id === id);
          state.tarifario = (state.tarifario || []).filter((x) => x.id !== id);
          saveState();
          if (deletedItem) scheduleTarifarioSync(deletedItem, true);
          showToast('Servicio eliminado del tarifario.');
          renderInventory(container);
        })
      );
      return;
    }

    document.getElementById('inv-search').addEventListener('input', (e) => {
      ui.inventorySearch = e.target.value;
      const pos = e.target.selectionStart;
      renderInventory(container);
      const ref = document.getElementById('inv-search');
      if (ref) {
        ref.focus();
        if (pos != null) ref.setSelectionRange(pos, pos);
      }
    });

    function openPartModal(existing) {
      openModal(
        existing ? 'Editar repuesto' : 'Nuevo repuesto',
        `<form id="part-form" class="stack">
          <div class="form-group">
            <label class="form-label" for="p-name">Nombre del repuesto *</label>
            <input id="p-name" class="input" required placeholder="Ej. Módulo OLED" value="${escapeHtml(existing ? existing.name : '')}" />
          </div>
          <div class="form-group">
            <label class="form-label" for="p-model">Modelo compatible</label>
            <input id="p-model" class="input" placeholder="Ej. Samsung A20s" value="${escapeHtml(existing ? existing.compatibleModel : '')}" />
          </div>
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label" for="p-stock">Cantidad en stock *</label>
              <input id="p-stock" class="input" type="number" min="0" required value="${existing ? existing.stockQuantity : 1}" />
            </div>
            <div class="form-group">
              <label class="form-label" for="p-cost">Costo unitario (${cur}) *</label>
              <input id="p-cost" class="input" type="number" step="0.01" min="0" required value="${existing ? existing.unitCost : ''}" />
            </div>
          </div>
          <button type="submit" class="btn btn-primary">Guardar repuesto</button>
        </form>`,
        () => {
          document.getElementById('part-form').addEventListener('submit', (e) => {
            e.preventDefault();
            const name = document.getElementById('p-name').value.trim();
            const compatibleModel = document.getElementById('p-model').value.trim();
            const stockQuantity = Math.max(0, parseInt(document.getElementById('p-stock').value, 10) || 0);
            const unitCost = Math.max(0, parseFloat(document.getElementById('p-cost').value) || 0);
            if (!name) return;
            const now = Date.now();
            if (existing) {
              const previousSnapshot = { ...existing };
              const keyChanged =
                sparePartSyncKey(existing.name, existing.compatibleModel) !== sparePartSyncKey(name, compatibleModel);
              existing.name = name;
              existing.compatibleModel = compatibleModel;
              existing.stockQuantity = stockQuantity;
              existing.unitCost = unitCost;
              existing.updatedAtMillis = now;
              saveState();
              if (keyChanged) scheduleSparePartSync(previousSnapshot, true);
              scheduleSparePartSync(existing, false);
            } else {
              const newPart = { id: now, name, compatibleModel, stockQuantity, unitCost, updatedAtMillis: now };
              state.spareParts.push(newPart);
              saveState();
              scheduleSparePartSync(newPart, false);
            }
            closeModal();
            showToast('Repuesto guardado.', 'success');
            render();
          });
        }
      );
    }

    document.getElementById('inv-add-btn').addEventListener('click', () => openPartModal(null));
    container.querySelectorAll('[data-stock-dec]').forEach((b) =>
      b.addEventListener('click', () => {
        const p = state.spareParts.find((x) => x.id === Number(b.getAttribute('data-stock-dec')));
        if (p && p.stockQuantity > 0) {
          p.stockQuantity -= 1;
          p.updatedAtMillis = Date.now();
          saveState();
          scheduleSparePartSync(p, false);
          renderInventory(container);
        }
      })
    );
    container.querySelectorAll('[data-stock-inc]').forEach((b) =>
      b.addEventListener('click', () => {
        const p = state.spareParts.find((x) => x.id === Number(b.getAttribute('data-stock-inc')));
        if (p) {
          p.stockQuantity += 1;
          p.updatedAtMillis = Date.now();
          saveState();
          scheduleSparePartSync(p, false);
          renderInventory(container);
        }
      })
    );
    container.querySelectorAll('[data-part-edit]').forEach((b) =>
      b.addEventListener('click', () => {
        const p = state.spareParts.find((x) => x.id === Number(b.getAttribute('data-part-edit')));
        if (p) openPartModal(p);
      })
    );
    container.querySelectorAll('[data-part-del]').forEach((b) =>
      b.addEventListener('click', () => {
        const id = Number(b.getAttribute('data-part-del'));
        const deletedPart = state.spareParts.find((x) => x.id === id);
        state.spareParts = state.spareParts.filter((x) => x.id !== id);
        saveState();
        if (deletedPart) scheduleSparePartSync(deletedPart, true);
        showToast('Repuesto eliminado.');
        renderInventory(container);
      })
    );
  }

  // ==================== Screen: Reports & Cashflow ====================
  function renderReportsAndCash(container) {
    const cur = state.settings.currency;
    const report = computeMonthlyReport(state.orders, state.cashMovements, ui.reportYear, ui.reportMonth);
    const dayMs = fromDateInputValue(ui.cashDayInput);
    const cash = computeCashBalance(
      state.orders,
      state.cashMovements,
      ui.cashFilterMode,
      ui.reportYear,
      ui.reportMonth,
      dayMs
    );

    const topIssues = ui.topRankingScope === 'MONTH' ? report.monthTopIssues : report.allTimeTopIssues;
    const topModels = ui.topRankingScope === 'MONTH' ? report.monthTopModels : report.allTimeTopModels;

    function renderRankingCard(title, items) {
      const maxCount = items.length ? items[0].count : 1;
      return `
        <div class="card stack">
          <h3 class="section-title">${title}</h3>
          ${
            items.length === 0
              ? '<div class="muted">Sin datos registrados en este período.</div>'
              : items
                  .map(
                    (it, idx) => `
                  <div>
                    <div class="card-header-row">
                      <span><strong>#${idx + 1}</strong> ${escapeHtml(it.name)}</span>
                      <span class="mono muted">${it.count} · ${formatCurrency(it.totalRevenue, cur)}</span>
                    </div>
                    <div class="rank-bar-track">
                      <div class="rank-bar-fill" style="width:${Math.max(10, Math.round((it.count / maxCount) * 100))}%"></div>
                    </div>
                  </div>
                `
                  )
                  .join('')
          }
        </div>
      `;
    }

    const vipActive = hasProAccess(vipLicense);

    container.innerHTML = `
      <div class="stack">
        <div class="card-header-row">
          <div class="segmented">
            <button type="button" class="segmented-btn ${ui.reportsSubTab === 'monthly' ? 'active' : ''}" data-rep-tab="monthly" style="display:inline-flex;align-items:center;gap:5px;">
              📊 Reportes del Mes ${!vipActive ? '<span class="badge-pro">PRO</span>' : ''}
            </button>
            <button type="button" class="segmented-btn ${ui.reportsSubTab === 'cash' ? 'active' : ''}" data-rep-tab="cash" style="display:inline-flex;align-items:center;gap:5px;">
              💵 Caja y Gastos ${!vipActive ? '<span class="badge-pro">PRO</span>' : ''}
            </button>
          </div>
          ${
            vipActive
              ? `<div style="display:flex;align-items:center;gap:6px;">
                   <button type="button" class="icon-btn" id="month-prev-btn" aria-label="Mes anterior">◀</button>
                   <strong style="min-width:140px;text-align:center;">${formatMonthYear(ui.reportYear, ui.reportMonth)}</strong>
                   <button type="button" class="icon-btn" id="month-next-btn" aria-label="Mes siguiente">▶</button>
                 </div>`
              : ''
          }
        </div>

        <button type="button" class="quick-tool-btn" id="reports-open-calc-btn" style="width:100%;">
          <div>
            <div style="font-weight:800;font-size:0.94rem;">🧮 Calculadora Rápida de Presupuestos y Cuotas</div>
            <div class="muted" style="font-size:0.78rem;">Calcula el total a cobrar con comisiones de Mercado Pago / tarjetas y crea la orden directo.</div>
          </div>
          <span style="font-weight:900;color:var(--primary);">Abrir →</span>
        </button>

        ${
          !vipActive
            ? `
          <div class="pro-lock-card">
            <div class="pro-lock-icon">${ui.reportsSubTab === 'cash' ? '💵' : '📊'}</div>
            <span class="badge-pro">Función TallerFix PRO</span>
            <h2 class="section-title" style="margin:0;">
              ${ui.reportsSubTab === 'cash' ? 'Control de Caja y Gastos' : 'Reportes Mensuales y Exportación en PDF'}
            </h2>
            <p class="muted" style="max-width:460px;margin:0;">
              ${
                ui.reportsSubTab === 'cash'
                  ? 'Registra ingresos por accesorios, gastos del taller y calcula tu saldo real en caja por día o por mes con TallerFix PRO.'
                  : 'Consulta facturación mensual, ganancia neta real, Top 5 de fallas y modelos, y exporta tus reportes a PDF con TallerFix PRO.'
              }
            </p>
            <button type="button" class="btn btn-vip-gold" id="reports-unlock-pro-btn">👑 Activar TallerFix PRO / VIP</button>
          </div>
        `
            : ui.reportsSubTab === 'monthly'
            ? `
          <div class="grid-4">
            <div class="card">
              <div class="kpi-label">Facturado</div>
              <div class="kpi-value" style="font-size:1.25rem;color:#1D4ED8">${formatCurrency(report.totalBilled, cur)}</div>
            </div>
            <div class="card">
              <div class="kpi-label">Costo repuestos</div>
              <div class="kpi-value" style="font-size:1.25rem;color:#B45309">${formatCurrency(report.totalPartCost, cur)}</div>
            </div>
            <div class="card">
              <div class="kpi-label">Ganancia neta</div>
              <div class="kpi-value" style="font-size:1.25rem;color:#047857">${formatCurrency(report.netRepairProfit, cur)}</div>
            </div>
            <div class="card">
              <div class="kpi-label">Equipos listos/entreg.</div>
              <div class="kpi-value" style="font-size:1.25rem;">${report.repairedAndDeliveredCount}</div>
            </div>
          </div>

          <div class="card card-header-row">
            <div>
              <div class="section-title">Rankings Top 5</div>
              <div class="muted">Fallas y modelos más frecuentes</div>
            </div>
            <div class="segmented">
              <button type="button" class="segmented-btn ${ui.topRankingScope === 'MONTH' ? 'active' : ''}" data-scope="MONTH">Este mes</button>
              <button type="button" class="segmented-btn ${ui.topRankingScope === 'ALL_TIME' ? 'active' : ''}" data-scope="ALL_TIME">Historial total</button>
            </div>
          </div>

          <div class="grid-2">
            ${renderRankingCard('Top 5 Fallas más frecuentes', topIssues)}
            ${renderRankingCard('Top 5 Modelos más reparados', topModels)}
          </div>

          <button type="button" class="btn btn-primary btn-full" id="print-monthly-report-btn">🖨️ Imprimir / Guardar Reporte Mensual (PDF)</button>
        `
            : `
          <div class="card stack">
            <div class="card-header-row">
              <div class="segmented">
                <button type="button" class="segmented-btn ${ui.cashFilterMode === 'MES' ? 'active' : ''}" data-cash-mode="MES">Por Mes</button>
                <button type="button" class="segmented-btn ${ui.cashFilterMode === 'DIA' ? 'active' : ''}" data-cash-mode="DIA">Por Día</button>
              </div>
              ${
                ui.cashFilterMode === 'DIA'
                  ? `<input type="date" id="cash-day-picker" class="input" style="width:auto;" value="${ui.cashDayInput}" />`
                  : ''
              }
              <button type="button" class="btn btn-primary" id="add-cash-mov-btn">+ Registrar movimiento</button>
            </div>

            <div class="profit-box">
              <div class="meta-item-label" style="color:#065F46;">SALDO REAL EN CAJA</div>
              <div class="mono" style="font-size:1.8rem;font-weight:800;margin:4px 0;">${formatCurrency(cash.realCashBalance, cur)}</div>
              <div class="muted" style="color:#065F46;">
                Ganancia reparaciones: ${formatCurrency(cash.repairNetProfit, cur)} + Ingresos extra: ${formatCurrency(cash.extraIncome, cur)} − Gastos taller: ${formatCurrency(cash.workshopExpenses, cur)}
              </div>
            </div>
          </div>

          ${
            cash.movements.length === 0
              ? `<div class="card" style="text-align:center;padding:24px;">
                   <div class="section-title">Sin movimientos de caja en este período</div>
                   <p class="muted">Registra ventas de accesorios (vidrios, fundas, cargadores) o gastos de insumos/alquiler.</p>
                 </div>`
              : cash.movements
                  .map((m) => {
                    const isIncome = m.type === 'INGRESO_EXTRA';
                    return `
                    <div class="card card-header-row">
                      <div>
                        <span class="badge ${isIncome ? 'badge-listo' : 'badge-repuesto'}">${isIncome ? 'Ingreso extra' : 'Gasto del taller'}</span>
                        <div style="font-weight:800;margin-top:4px;">${escapeHtml(m.category)} — ${escapeHtml(m.description)}</div>
                        <div class="muted">${formatDateTime(m.timestampMillis)}</div>
                      </div>
                      <div style="display:flex;align-items:center;gap:10px;">
                        <strong class="mono" style="color:${isIncome ? '#047857' : '#B91C1C'}">${isIncome ? '+' : '-'}${formatCurrency(m.amount, cur)}</strong>
                        <button type="button" class="icon-btn" data-del-cash="${m.id}" aria-label="Eliminar">🗑️</button>
                      </div>
                    </div>
                  `;
                  })
                  .join('')
          }
        `
        }
      </div>
    `;

    container.querySelectorAll('[data-rep-tab]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.reportsSubTab = b.getAttribute('data-rep-tab');
        render();
      })
    );

    const reportsCalcBtn = document.getElementById('reports-open-calc-btn');
    if (reportsCalcBtn) {
      reportsCalcBtn.addEventListener('click', () => openBudgetCalculatorModal());
    }

    const unlockReportsBtn = document.getElementById('reports-unlock-pro-btn');
    if (unlockReportsBtn) {
      unlockReportsBtn.addEventListener('click', () => {
        openAccountVipModal(
          'vip',
          ui.reportsSubTab === 'cash' ? 'Control de Caja y Gastos' : 'Reportes Mensuales y exportación en PDF'
        );
      });
      return;
    }

    document.getElementById('month-prev-btn').addEventListener('click', () => {
      const d = new Date(ui.reportYear, ui.reportMonth - 1, 1);
      ui.reportYear = d.getFullYear();
      ui.reportMonth = d.getMonth();
      render();
    });
    document.getElementById('month-next-btn').addEventListener('click', () => {
      const d = new Date(ui.reportYear, ui.reportMonth + 1, 1);
      ui.reportYear = d.getFullYear();
      ui.reportMonth = d.getMonth();
      render();
    });

    container.querySelectorAll('[data-scope]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.topRankingScope = b.getAttribute('data-scope');
        renderReportsAndCash(container);
      })
    );

    const printReportBtn = document.getElementById('print-monthly-report-btn');
    if (printReportBtn) {
      printReportBtn.addEventListener('click', () => {
        const printArea = document.getElementById('print-area');
        printArea.innerHTML = `
          <div style="font-family:sans-serif;padding:16px;">
            <h1>${escapeHtml(state.settings.workshopName)} — Reporte ${formatMonthYear(ui.reportYear, ui.reportMonth)}</h1>
            <p>Total facturado: <strong>${formatCurrency(report.totalBilled, cur)}</strong> | Costo repuestos: <strong>${formatCurrency(report.totalPartCost, cur)}</strong> | Ganancia neta: <strong>${formatCurrency(report.netRepairProfit, cur)}</strong></p>
            <p>Ingresos extra: <strong>${formatCurrency(report.extraIncome, cur)}</strong> | Gastos: <strong>${formatCurrency(report.workshopExpenses, cur)}</strong> | Saldo real caja: <strong>${formatCurrency(report.realCashBalance, cur)}</strong></p>
            <p>Equipos reparados / entregados: <strong>${report.repairedAndDeliveredCount}</strong></p>
          </div>
        `;
        window.print();
      });
    }

    container.querySelectorAll('[data-cash-mode]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.cashFilterMode = b.getAttribute('data-cash-mode');
        renderReportsAndCash(container);
      })
    );

    const dayPicker = document.getElementById('cash-day-picker');
    if (dayPicker) {
      dayPicker.addEventListener('change', (e) => {
        ui.cashDayInput = e.target.value;
        renderReportsAndCash(container);
      });
    }

    const addCashBtn = document.getElementById('add-cash-mov-btn');
    if (addCashBtn) {
      addCashBtn.addEventListener('click', () => {
        openModal(
          'Registrar movimiento de caja',
          `<form id="cash-mov-form" class="stack">
            <div class="form-group">
              <label class="form-label" for="cm-type">Tipo</label>
              <select id="cm-type" class="select">
                <option value="INGRESO_EXTRA">Ingreso extra (accesorios, vidrios, cables)</option>
                <option value="EGRESO_GASTO">Gasto del taller (insumos, alquiler, herramientas)</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label" for="cm-cat">Categoría *</label>
              <input id="cm-cat" class="input" required placeholder="Ej. Accesorios / Insumos" />
            </div>
            <div class="form-group">
              <label class="form-label" for="cm-desc">Descripción *</label>
              <input id="cm-desc" class="input" required placeholder="Ej. Venta vidrio templado / Flux y estaño" />
            </div>
            <div class="form-group">
              <label class="form-label" for="cm-amount">Monto (${cur}) *</label>
              <input id="cm-amount" class="input" type="number" step="0.01" min="0.01" required />
            </div>
            <button type="submit" class="btn btn-primary">Guardar movimiento</button>
          </form>`,
          () => {
            document.getElementById('cash-mov-form').addEventListener('submit', (e) => {
              e.preventDefault();
              const type = document.getElementById('cm-type').value;
              const category = document.getElementById('cm-cat').value.trim();
              const description = document.getElementById('cm-desc').value.trim();
              const amount = Math.max(0, parseFloat(document.getElementById('cm-amount').value) || 0);
              if (!category || !description || amount <= 0) return;
              const ts = ui.cashFilterMode === 'DIA' ? fromDateInputValue(ui.cashDayInput) : Date.now();
              const newMovement = { id: Date.now(), type, category, description, amount, timestampMillis: ts };
              state.cashMovements.push(newMovement);
              saveState();
              scheduleCashMovementSync(newMovement, false);
              closeModal();
              showToast('Movimiento registrado.', 'success');
              renderReportsAndCash(container);
            });
          }
        );
      });
    }

    container.querySelectorAll('[data-del-cash]').forEach((b) =>
      b.addEventListener('click', () => {
        const id = Number(b.getAttribute('data-del-cash'));
        const deletedMov = state.cashMovements.find((m) => m.id === id);
        state.cashMovements = state.cashMovements.filter((m) => m.id !== id);
        saveState();
        if (deletedMov) scheduleCashMovementSync(deletedMov, true);
        showToast('Movimiento eliminado.');
        renderReportsAndCash(container);
      })
    );
  }

  // ==================== Screen: Diagnostic Guides & FRP Recovery (100% Offline) ====================
  function renderFrpRecoverySection() {
    const steps = FRP_RECOVERY_STEPS;
    const idx = Math.max(0, Math.min(steps.length - 1, ui.frpStepIndex || 0));
    const step = steps[idx];
    const completed = Array.isArray(ui.frpCompletedSteps) ? ui.frpCompletedSteps : [];
    const isDone = completed.includes(step.stepNumber);
    const frequentClients = extractFrequentClients(state.orders).slice(0, 4);

    return `
      <div class="stack">
        <div class="card frp-hero-card stack">
          <div class="card-header-row">
            <div>
              <div class="section-title" style="color:#1E3A8A;">🔐 Recuperación de Cuenta Google / iCloud (FRP)</div>
              <div class="muted">Asistente interactivo de 4 pasos legítimos para resolver bloqueos post-formateo junto al cliente.</div>
            </div>
            <span class="badge badge-diagnostico">${completed.length}/${steps.length} completados</span>
          </div>
          <div class="rank-bar-track" style="background:#FFFFFF;">
            <div class="rank-bar-fill" style="width:${Math.round((completed.length / steps.length) * 100)}%;background:var(--emerald);"></div>
          </div>
          <div class="chip-row">
            ${steps
              .map((s, sIdx) => {
                const done = completed.includes(s.stepNumber);
                const active = sIdx === idx;
                return `<button type="button" class="filter-chip ${active ? 'active' : ''}" data-frp-step="${sIdx}">${done ? '✅ ' : ''}${s.stepNumber}. ${escapeHtml(s.shortTitle)}</button>`;
              })
              .join('')}
          </div>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <span class="badge badge-diagnostico">${escapeHtml(step.badge)}</span>
            <label style="display:inline-flex;align-items:center;gap:6px;font-weight:700;font-size:0.86rem;cursor:pointer;">
              <input type="checkbox" id="frp-step-done-toggle" ${isDone ? 'checked' : ''} />
              <span>${isDone ? 'Paso completado' : 'Marcar paso listo'}</span>
            </label>
          </div>

          <div>
            <h2 class="section-title" style="font-size:1.12rem;">${escapeHtml(step.title)}</h2>
            <p class="muted" style="margin:6px 0 0;">${escapeHtml(step.summary)}</p>
          </div>

          ${
            step.highlightWarning
              ? `<div class="frp-alert-24h">⚠️ ${escapeHtml(step.highlightWarning)}</div>`
              : ''
          }

          <div class="stack" style="gap:8px;">
            ${step.details
              .map(
                (line, lineIdx) => `
              <div class="card-subtle" style="display:flex;gap:10px;align-items:flex-start;">
                <span class="badge badge-code">${lineIdx + 1}</span>
                <span>${escapeHtml(line)}</span>
              </div>
            `
              )
              .join('')}
          </div>

          ${
            step.hasGoogleRecoveryActions
              ? `
            <div class="stack" style="padding-top:6px;border-top:1px solid var(--border);">
              <a href="${GOOGLE_ACCOUNT_RECOVERY_URL}" target="_blank" rel="noopener noreferrer" class="btn btn-primary btn-full" id="frp-open-google-btn">
                🌐 Abrir Recuperación de Google
              </a>
              <div class="card-subtle stack">
                <div class="form-group">
                  <label class="form-label" for="frp-client-phone">WhatsApp del cliente (opcional — si lo dejas vacío puedes elegir contacto)</label>
                  <input id="frp-client-phone" class="input" type="tel" placeholder="Ej. 11 2753-7869" value="${escapeHtml(ui.frpWhatsappPhone)}" />
                </div>
                ${
                  frequentClients.length > 0 && !ui.frpWhatsappPhone.trim()
                    ? `<div class="chip-row">
                         ${frequentClients
                           .map(
                             (c, cIdx) => `<button type="button" class="filter-chip" data-frp-pick-client="${cIdx}">${escapeHtml(c.clientName)} (${escapeHtml(c.clientPhone)})</button>`
                           )
                           .join('')}
                       </div>`
                    : ''
                }
                <button type="button" class="btn btn-whatsapp btn-full" id="frp-send-wa-btn">
                  💬 Enviar enlace de recuperación por WhatsApp al cliente
                </button>
              </div>
            </div>
          `
              : ''
          }

          ${
            Array.isArray(step.brandSupportItems) && step.brandSupportItems.length
              ? `
            <div class="stack" style="gap:8px;">
              ${step.brandSupportItems
                .map(
                  (item, bIdx) => `
                <div class="frp-brand-card ${bIdx === 0 ? 'frp-brand-mandatory' : ''}">
                  <div style="font-weight:800;margin-bottom:2px;">${escapeHtml(item.brand)}</div>
                  <div class="muted" style="color:var(--ink);">${escapeHtml(item.detail)}</div>
                </div>
              `
                )
                .join('')}
            </div>
          `
              : ''
          }

          <div style="display:flex;gap:10px;padding-top:6px;">
            ${idx > 0 ? `<button type="button" class="btn btn-outline" id="frp-prev-btn" style="flex:1;">← Anterior</button>` : ''}
            ${
              idx < steps.length - 1
                ? `<button type="button" class="btn btn-primary" id="frp-next-btn" style="flex:1.4;">Siguiente paso →</button>`
                : `<button type="button" class="btn btn-emerald" id="frp-finish-btn" style="flex:1.4;">✓ Completar guía</button>`
            }
          </div>
        </div>
      </div>
    `;
  }

  function launchPixelHardwareTestOverlay() {
    const colors = [
      { label: 'Rojo', hex: '#EF4444', darkText: false },
      { label: 'Verde', hex: '#22C55E', darkText: true },
      { label: 'Azul', hex: '#3B82F6', darkText: false },
      { label: 'Blanco', hex: '#FFFFFF', darkText: true },
      { label: 'Negro', hex: '#0F172A', darkText: false }
    ];
    let idx = 0;
    const overlay = document.createElement('div');
    overlay.className = 'hw-fullscreen-overlay';
    overlay.setAttribute('id', 'hw-pixel-overlay');

    function draw() {
      const c = colors[idx % colors.length];
      overlay.style.backgroundColor = c.hex;
      overlay.innerHTML = `
        <div class="hw-pixel-topbar">
          <span>Color ${idx + 1}/${colors.length}: <strong>${c.label}</strong> · Toca la pantalla para cambiar</span>
          <button type="button" class="btn btn-outline btn-compact" id="hw-pixel-exit-btn" style="background:rgba(255,255,255,0.92);color:#0F172A;">Salir ✕</button>
        </div>
      `;
      const exitBtn = document.getElementById('hw-pixel-exit-btn');
      if (exitBtn) {
        exitBtn.addEventListener('click', (e) => {
          e.stopPropagation();
          overlay.remove();
        });
      }
    }

    overlay.addEventListener('click', () => {
      idx = (idx + 1) % colors.length;
      draw();
    });

    document.body.appendChild(overlay);
    draw();
  }

  function launchTouchGridHardwareTestOverlay() {
    const totalCells = 60;
    const touched = new Set();
    const overlay = document.createElement('div');
    overlay.className = 'hw-fullscreen-overlay';
    overlay.style.backgroundColor = '#0F172A';
    overlay.innerHTML = `
      <div class="hw-touch-hud">
        <span id="hw-touch-counter">Táctil: 0 / ${totalCells} zonas</span>
        <div style="display:flex;gap:8px;">
          <button type="button" class="btn btn-outline btn-compact" id="hw-touch-clear-btn" style="background:rgba(255,255,255,0.92);color:#0F172A;">Limpiar</button>
          <button type="button" class="btn btn-danger btn-compact" id="hw-touch-exit-btn">Salir ✕</button>
        </div>
      </div>
      <div class="hw-touch-grid" id="hw-touch-grid">
        ${Array.from({ length: totalCells }, (_, i) => `<div class="hw-touch-cell" data-cell="${i}"></div>`).join('')}
      </div>
    `;
    document.body.appendChild(overlay);

    const grid = document.getElementById('hw-touch-grid');
    const counter = document.getElementById('hw-touch-counter');
    let pointerDown = false;

    function markCellAt(clientX, clientY) {
      const el = document.elementFromPoint(clientX, clientY);
      if (!el || !el.classList || !el.classList.contains('hw-touch-cell')) return;
      const cellIdx = el.getAttribute('data-cell');
      if (!touched.has(cellIdx)) {
        touched.add(cellIdx);
        el.classList.add('is-touched');
        if (counter) {
          counter.textContent = touched.size === totalCells
            ? `✓ ¡Táctil completo (${totalCells}/${totalCells})!`
            : `Táctil: ${touched.size} / ${totalCells} zonas`;
        }
      }
    }

    grid.addEventListener('pointerdown', (e) => {
      e.preventDefault();
      pointerDown = true;
      markCellAt(e.clientX, e.clientY);
    });
    grid.addEventListener('pointermove', (e) => {
      if (!pointerDown) return;
      markCellAt(e.clientX, e.clientY);
    });
    window.addEventListener('pointerup', () => { pointerDown = false; });
    grid.addEventListener('touchmove', (e) => {
      e.preventDefault();
      if (e.touches && e.touches[0]) {
        markCellAt(e.touches[0].clientX, e.touches[0].clientY);
      }
    }, { passive: false });

    document.getElementById('hw-touch-clear-btn').addEventListener('click', () => {
      touched.clear();
      grid.querySelectorAll('.hw-touch-cell').forEach((c) => c.classList.remove('is-touched'));
      if (counter) counter.textContent = `Táctil: 0 / ${totalCells} zonas`;
    });
    document.getElementById('hw-touch-exit-btn').addEventListener('click', () => {
      overlay.remove();
    });
  }

  function openHardwareTestHubModal() {
    let toneCtx = null;
    let toneOsc = null;
    let micCtx = null;
    let micStream = null;
    let micRaf = 0;

    function stopTone() {
      if (toneOsc) {
        try { toneOsc.stop(); } catch (_e) {}
        try { toneOsc.disconnect(); } catch (_e) {}
        toneOsc = null;
      }
      if (toneCtx) {
        try { toneCtx.close(); } catch (_e) {}
        toneCtx = null;
      }
      const btn = document.getElementById('hw-speaker-btn');
      if (btn) btn.textContent = '🔊 Probar Parlante (1 kHz)';
    }

    function stopMic() {
      if (micRaf) {
        cancelAnimationFrame(micRaf);
        micRaf = 0;
      }
      if (micStream) {
        try { micStream.getTracks().forEach((t) => t.stop()); } catch (_e) {}
        micStream = null;
      }
      if (micCtx) {
        try { micCtx.close(); } catch (_e) {}
        micCtx = null;
      }
      const btn = document.getElementById('hw-mic-btn');
      if (btn) btn.textContent = '🎙️ Iniciar medidor en vivo';
      const fill = document.getElementById('hw-mic-fill');
      if (fill) fill.style.width = '0%';
    }

    openModal(
      'Test de Hardware del Equipo',
      `<div class="stack">
        <p class="muted" style="margin:0;">Prueba pantalla, táctil, vibración, parlante y micrófono antes de entregar o recibir un equipo.</p>

        <div class="card-subtle stack" style="gap:8px;">
          <div style="font-weight:800;">1. Pantalla y Píxeles</div>
          <div class="muted" style="font-size:0.82rem;">Alterna Rojo, Verde, Azul, Blanco y Negro en pantalla completa para detectar manchas o píxeles muertos.</div>
          <button type="button" class="btn btn-primary" id="hw-open-pixel-btn">🎨 Abrir Test de Pantalla</button>
        </div>

        <div class="card-subtle stack" style="gap:8px;">
          <div style="font-weight:800;">2. Táctil (Cuadrícula 6×10)</div>
          <div class="muted" style="font-size:0.82rem;">Desliza el dedo por toda la cuadrícula para comprobar zonas muertas del touch.</div>
          <button type="button" class="btn btn-primary" id="hw-open-touch-btn">👆 Abrir Test Táctil</button>
        </div>

        <div class="card-subtle stack" style="gap:8px;">
          <div style="font-weight:800;">3. Vibración y Parlante</div>
          <div class="grid-2">
            <button type="button" class="btn btn-outline-primary" id="hw-vibrate-btn">📳 Vibrar</button>
            <button type="button" class="btn btn-outline-primary" id="hw-speaker-btn">🔊 Probar Parlante (1 kHz)</button>
          </div>
        </div>

        <div class="card-subtle stack" style="gap:8px;">
          <div style="font-weight:800;">4. Micrófono (Medidor en vivo)</div>
          <div class="muted" style="font-size:0.82rem;">Solo mide el nivel de entrada sin grabar ni guardar audio.</div>
          <div class="hw-mic-meter-track">
            <div class="hw-mic-meter-fill" id="hw-mic-fill"></div>
          </div>
          <div class="muted mono" id="hw-mic-status" style="font-size:0.8rem;">En espera</div>
          <button type="button" class="btn btn-outline-primary" id="hw-mic-btn">🎙️ Iniciar medidor en vivo</button>
        </div>
      </div>`,
      () => {
        setModalCleanup(() => {
          stopTone();
          stopMic();
        });

        document.getElementById('hw-open-pixel-btn').addEventListener('click', () => {
          closeModal();
          launchPixelHardwareTestOverlay();
        });

        document.getElementById('hw-open-touch-btn').addEventListener('click', () => {
          closeModal();
          launchTouchGridHardwareTestOverlay();
        });

        document.getElementById('hw-vibrate-btn').addEventListener('click', () => {
          if (navigator.vibrate) {
            const ok = navigator.vibrate([260, 120, 260]);
            showToast(ok ? 'Vibración activada 📳' : 'Este navegador no reportó soporte de vibración.', ok ? 'success' : 'info');
          } else {
            showToast('La API de vibración no está disponible en este dispositivo/navegador.', 'info');
          }
        });

        document.getElementById('hw-speaker-btn').addEventListener('click', async () => {
          if (toneOsc) {
            stopTone();
            return;
          }
          try {
            const AudioCtx = window.AudioContext || window.webkitAudioContext;
            toneCtx = new AudioCtx();
            if (toneCtx.state === 'suspended') await toneCtx.resume();
            const osc = toneCtx.createOscillator();
            const gain = toneCtx.createGain();
            osc.type = 'sine';
            osc.frequency.value = 1000;
            gain.gain.value = 0.2;
            osc.connect(gain);
            gain.connect(toneCtx.destination);
            osc.start();
            toneOsc = osc;
            document.getElementById('hw-speaker-btn').textContent = '⏹️ Detener tono (1 kHz)';
          } catch (_e) {
            stopTone();
            showToast('No se pudo reproducir el tono en este navegador.', 'error');
          }
        });

        document.getElementById('hw-mic-btn').addEventListener('click', async () => {
          if (micStream) {
            stopMic();
            const st = document.getElementById('hw-mic-status');
            if (st) st.textContent = 'Detenido';
            return;
          }
          if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            showToast('Tu navegador no permite acceso al micrófono.', 'error');
            return;
          }
          try {
            micStream = await navigator.mediaDevices.getUserMedia({ audio: true });
            const AudioCtx = window.AudioContext || window.webkitAudioContext;
            micCtx = new AudioCtx();
            const source = micCtx.createMediaStreamSource(micStream);
            const analyser = micCtx.createAnalyser();
            analyser.fftSize = 256;
            source.connect(analyser);
            const buf = new Uint8Array(analyser.fftSize);
            document.getElementById('hw-mic-btn').textContent = '⏹️ Detener micrófono';

            const tick = () => {
              if (!micStream) return;
              analyser.getByteTimeDomainData(buf);
              let sumSq = 0;
              for (let i = 0; i < buf.length; i += 1) {
                const norm = (buf[i] - 128) / 128;
                sumSq += norm * norm;
              }
              const rms = Math.sqrt(sumSq / buf.length);
              const pct = Math.min(100, Math.round(rms * 280));
              const fillEl = document.getElementById('hw-mic-fill');
              const statusEl = document.getElementById('hw-mic-status');
              if (fillEl) fillEl.style.width = `${pct}%`;
              if (statusEl) {
                const db = rms > 0.0001 ? Math.round(20 * Math.log10(rms)) : -60;
                statusEl.textContent = `Nivel en vivo: ${pct}% (${db} dBFS)`;
              }
              micRaf = requestAnimationFrame(tick);
            };
            tick();
          } catch (_err) {
            stopMic();
            const statusEl = document.getElementById('hw-mic-status');
            if (statusEl) statusEl.textContent = 'Permiso de micrófono denegado o no disponible.';
            showToast('Permiso de micrófono requerido para medir el audio.', 'error');
          }
        });
      }
    );
  }

  function copyTextToClipboard(text, successMsg) {
    const clean = String(text || '');
    if (!clean) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard
        .writeText(clean)
        .then(() => {
          if (successMsg) showToast(successMsg, 'success');
        })
        .catch(() => {
          fallbackCopyText(clean, successMsg);
        });
    } else {
      fallbackCopyText(clean, successMsg);
    }
  }

  function fallbackCopyText(text, successMsg) {
    try {
      const ta = document.createElement('textarea');
      ta.value = text;
      ta.style.position = 'fixed';
      ta.style.left = '-9999px';
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      document.body.removeChild(ta);
      if (successMsg) showToast(successMsg, 'success');
    } catch (_e) {
      showToast('Copiado no disponible en este navegador.', 'info');
    }
  }

  function renderSecretCodeCardsHtml(list) {
    if (!list.length) {
      return `
        <div class="card" style="text-align:center;padding:18px;">
          <div style="font-weight:800;color:var(--ink);">Sin resultados para "${escapeHtml(ui.secretCodeSearch)}"</div>
          <div class="muted" style="margin-top:4px;">Prueba buscando "hardware", "IMEI", "batería" o "ingeniero".</div>
        </div>
      `;
    }
    return list
      .map(
        (item) => `
          <div class="secret-code-card ${item.destructive ? 'is-destructive' : ''}">
            <div class="card-header-row" style="gap:8px;">
              <span class="badge badge-diagnostico">${escapeHtml(item.brandLabel)}</span>
              <span class="secret-risk-badge ${item.destructive ? 'secret-risk-warn' : 'secret-risk-safe'}">
                ${item.destructive ? '⚠️ Advertencia: borra datos' : '✓ Solo diagnóstico'}
              </span>
            </div>
            <div class="secret-code-value">${escapeHtml(item.code)}</div>
            <div style="font-weight:800;color:var(--ink);font-size:0.96rem;">${escapeHtml(item.title)}</div>
            <div class="muted">${escapeHtml(item.description)}</div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:2px;">
              <button type="button" class="btn btn-outline-primary" data-copy-secret-code="${escapeHtml(item.code)}" style="flex:1;">
                📋 Copiar código
              </button>
              <a class="btn ${item.destructive ? 'btn-outline-danger' : 'btn-primary'}" href="tel:${encodeURIComponent(item.code)}" style="flex:1;text-decoration:none;display:inline-flex;align-items:center;justify-content:center;">
                📞 Marcar código
              </a>
            </div>
          </div>
        `
      )
      .join('');
  }

  function renderImeiLuhnStatusHtml(validation) {
    const cls =
      validation.status === 'VALID'
        ? 'is-valid'
        : validation.status === 'INVALID_CHECKSUM' || validation.status === 'TOO_LONG'
          ? 'is-invalid'
          : validation.status === 'INCOMPLETE'
            ? 'is-incomplete'
            : '';
    const title =
      validation.status === 'VALID'
        ? '✅ IMEI válido (Luhn OK · 15/15)'
        : validation.status === 'INVALID_CHECKSUM'
          ? '❌ IMEI inválido (error de Luhn)'
          : validation.status === 'INCOMPLETE'
            ? `⏳ IMEI incompleto (${validation.sanitizedDigits.length}/15 dígitos)`
            : validation.status === 'TOO_LONG'
              ? '❌ Excede 15 dígitos'
              : 'ℹ️ Esperando IMEI (0/15)';
    return `
      <div class="imei-status-box ${cls}">
        <div style="font-weight:800;font-size:0.9rem;">${title}</div>
        <div style="font-size:0.84rem;line-height:1.4;">${escapeHtml(validation.message)}</div>
      </div>
    `;
  }

  function renderSecretCodesAndImeiSection() {
    const filteredCodes = filterSecretCodes(ui.secretCodeSearch, ui.secretCodeBrand);
    const imeiValidation = validateImeiLuhn(ui.imeiCheckInput);

    return `
      <div class="stack">
        <div class="card frp-hero-card stack" id="codes-imei-hero-card">
          <div>
            <div class="section-title" style="color:#1E3A8A;">📟 Códigos Secretos e IMEI (ENACOM)</div>
            <div class="muted">Directorio técnico de códigos por marca + verificador local con algoritmo de Luhn y consulta oficial en ENACOM Argentina.</div>
          </div>
          <div class="segmented" style="width:100%;display:grid;grid-template-columns:1fr 1fr;">
            <button type="button" class="segmented-btn ${ui.codesImeiInnerTab !== 'imei' ? 'active' : ''}" data-codes-inner="codes">🔍 Códigos Secretos</button>
            <button type="button" class="segmented-btn ${ui.codesImeiInnerTab === 'imei' ? 'active' : ''}" data-codes-inner="imei">🛡️ Verificador IMEI</button>
          </div>
        </div>

        ${
          ui.codesImeiInnerTab === 'imei'
            ? `
          <div class="card stack">
            <div>
              <div class="section-title">Verificador Rápido de IMEI (ENACOM Argentina)</div>
              <div class="muted">Valida al instante el dígito verificador con el algoritmo de Luhn antes de consultar en el portal oficial.</div>
            </div>
            <div style="display:flex;gap:8px;align-items:center;">
              <input
                type="text"
                inputmode="numeric"
                maxlength="15"
                id="imei-enacom-input"
                class="input"
                style="font-family:var(--font-mono);font-weight:700;letter-spacing:0.05em;"
                placeholder="Ej. 356938035643809 (15 dígitos)"
                value="${escapeHtml(ui.imeiCheckInput)}"
              />
              <button type="button" class="btn btn-outline btn-compact" id="imei-paste-clip-btn" title="Pegar desde portapapeles">📋 Pegar</button>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button type="button" class="btn btn-outline-primary" id="imei-pick-order-btn" style="flex:1;">🧾 Pegar desde orden</button>
              ${ui.imeiCheckInput ? '<button type="button" class="btn btn-outline" id="imei-clear-btn">Limpiar</button>' : ''}
            </div>
            <div id="imei-luhn-status-box">
              ${renderImeiLuhnStatusHtml(imeiValidation)}
            </div>
            <button type="button" class="btn btn-primary btn-full" id="imei-open-enacom-btn">
              🌐 Consultar en ENACOM Oficial
            </button>
            <div class="muted" style="font-size:0.8rem;">
              Al tocar el botón se copia el IMEI al portapapeles y se abre ${escapeHtml(ENACOM_OFFICIAL_URL)} para verificar si está habilitado o en banda negativa.
            </div>
          </div>
        `
            : `
          <div class="card stack">
            <input
              type="search"
              id="secret-codes-search"
              class="input"
              placeholder="Buscar por marca o función (test hardware, IMEI, batería, versión software, ingeniero...)"
              value="${escapeHtml(ui.secretCodeSearch)}"
            />
            <div class="chip-row">
              <button type="button" class="filter-chip ${ui.secretCodeBrand === 'ALL' ? 'active' : ''}" data-secret-brand="ALL">
                Todas (${filterSecretCodes(ui.secretCodeSearch, 'ALL').length})
              </button>
              ${SECRET_CODE_BRANDS.map(
                (b) =>
                  `<button type="button" class="filter-chip ${ui.secretCodeBrand === b.id ? 'active' : ''}" data-secret-brand="${b.id}">${escapeHtml(b.label)}</button>`
              ).join('')}
            </div>
            <div class="muted" id="secret-codes-count">${filteredCodes.length} código(s) encontrado(s)</div>
          </div>
          <div class="stack" id="secret-codes-results">
            ${renderSecretCodeCardsHtml(filteredCodes)}
          </div>
        `
        }
      </div>
    `;
  }

  function renderPhoneBackSvgHtml(entry) {
    const brand = String((entry && entry.brand) || 'SAMSUNG').toUpperCase();
    const layout = String((entry && entry.cameraLayout) || 'TRIPLE_VERTICAL_ISLAND');
    const fp = String((entry && entry.fingerprintLocation) || '');
    const connector = String((entry && entry.connectorType) || 'USB-C');
    const code = String((entry && entry.technicalCode) || '');

    const chassisFill =
      brand === 'MOTOROLA'
        ? '#1E3A8A'
        : brand === 'XIAOMI'
          ? '#27272A'
          : brand === 'IPHONE'
            ? '#334155'
            : '#1E293B';

    const lens = (cx, cy, r) =>
      `<circle cx="${cx}" cy="${cy}" r="${r}" fill="#020617" stroke="#64748B" stroke-width="1.4"/>` +
      `<circle cx="${cx}" cy="${cy}" r="${(r * 0.58).toFixed(1)}" fill="#0F172A"/>` +
      `<circle cx="${(cx - r * 0.22).toFixed(1)}" cy="${(cy - r * 0.22).toFixed(1)}" r="${(r * 0.2).toFixed(1)}" fill="#38BDF8" opacity="0.8"/>`;

    const flash = (cx, cy, r = 2.6) =>
      `<circle cx="${cx}" cy="${cy}" r="${r}" fill="#FDE68A" stroke="#F59E0B" stroke-width="0.9"/>`;

    let cameraSvg = '';
    if (layout === 'SINGLE_CORNER') {
      cameraSvg =
        `<rect x="13" y="13" width="16" height="25" rx="7" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(21, 21, 5.2) +
        flash(21, 32, 2.5);
    } else if (layout === 'DUAL_VERTICAL_LOOSE') {
      cameraSvg = lens(21, 21, 5.0) + lens(21, 35, 5.0) + flash(32, 28, 2.5);
    } else if (layout === 'DUAL_VERTICAL_ISLAND') {
      const isIphoneWide = brand === 'IPHONE' && code.startsWith('A21');
      const islW = isIphoneWide ? 24 : 18;
      cameraSvg =
        `<rect x="12" y="12" width="${islW}" height="28" rx="6" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(19, 20, 4.4) +
        lens(19, 32, 4.4) +
        flash(12 + islW - 4.5, 26, 2.3);
    } else if (layout === 'DUAL_DIAGONAL_ISLAND') {
      cameraSvg =
        `<rect x="12" y="12" width="26" height="26" rx="6" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(20, 20, 4.5) +
        lens(30, 30, 4.5) +
        flash(30.5, 18.5, 2.3);
    } else if (layout === 'TRIPLE_VERTICAL_LOOSE') {
      cameraSvg = lens(21, 20, 4.7) + lens(21, 32.5, 4.7) + lens(21, 45, 4.7) + flash(32.5, 26, 2.5);
    } else if (layout === 'TRIPLE_VERTICAL_ISLAND') {
      cameraSvg =
        `<rect x="13" y="12" width="16" height="37" rx="7.5" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(21, 20, 4.1) +
        lens(21, 30.5, 4.1) +
        lens(21, 41, 4.1) +
        flash(35, 22, 2.5);
    } else if (layout === 'TRIPLE_TRIANGLE_PRO') {
      cameraSvg =
        `<rect x="12" y="12" width="28" height="28" rx="6.5" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(20, 20, 4.4) +
        lens(20, 32, 4.4) +
        lens(31.5, 26, 4.4) +
        flash(31.5, 17.5, 2.1) +
        `<circle cx="31.5" cy="34.5" r="2.2" fill="#1E293B" stroke="#475569" stroke-width="0.7"/>`;
    } else if (layout === 'QUAD_SAMSUNG_LOOSE') {
      cameraSvg =
        lens(21, 19, 4.5) +
        lens(21, 31, 4.5) +
        lens(21, 43, 4.5) +
        flash(32.5, 25, 2.4) +
        lens(32.5, 37, 3.3);
    } else if (layout === 'QUAD_RECTANGULAR_ISLAND') {
      cameraSvg =
        `<rect x="12" y="12" width="24" height="33" rx="5.5" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(19.5, 21, 3.8) +
        lens(29.5, 21, 3.8) +
        lens(19.5, 32, 3.8) +
        lens(29.5, 32, 3.8) +
        flash(24.5, 40.2, 2.1);
    } else if (layout === 'SQUARE_ISLAND_REAR_FP') {
      cameraSvg =
        `<rect x="13" y="12" width="52" height="31" rx="6" fill="#0B1120" stroke="#475569" stroke-width="1.2"/>` +
        lens(24, 21, 4.0) +
        lens(24, 34, 4.0) +
        flash(36, 21, 2.2) +
        `<circle cx="52" cy="27.5" r="6.2" fill="#1E293B" stroke="#38BDF8" stroke-width="1.3"/>`;
    }

    let fpSvg = '';
    if (fp === 'Lateral (botón)') {
      fpSvg =
        `<rect x="69" y="45" width="3.5" height="20" rx="1.6" fill="#38BDF8"/>` +
        `<line x1="53" y1="55" x2="69" y2="55" stroke="#38BDF8" stroke-width="1.3"/>`;
    } else if (fp === 'Trasero' && layout !== 'SQUARE_ISLAND_REAR_FP') {
      fpSvg =
        `<circle cx="39" cy="51" r="6.8" fill="#0F172A" stroke="#38BDF8" stroke-width="1.5"/>` +
        `<circle cx="39" cy="51" r="3.6" fill="none" stroke="#38BDF8" stroke-width="1" opacity="0.7"/>`;
    } else if (fp === 'En pantalla') {
      fpSvg =
        `<circle cx="39" cy="107" r="6.2" fill="#38BDF8" fill-opacity="0.18" stroke="#38BDF8" stroke-width="1.4" stroke-dasharray="3 2.5"/>` +
        `<circle cx="39" cy="107" r="3.2" fill="#38BDF8" fill-opacity="0.35"/>`;
    }

    const portW = connector === 'USB-C' ? 14 : connector === 'Micro-USB' ? 11.5 : 10;
    const portColor = connector === 'USB-C' ? '#38BDF8' : connector === 'Micro-USB' ? '#FBBF24' : '#E2E8F0';
    const portX = (78 - portW) / 2;
    const portSvg = `<rect x="${portX}" y="128" width="${portW}" height="4" rx="2" fill="${portColor}"/>`;

    return `
      <svg class="model-back-svg" viewBox="0 0 78 138" role="img" aria-label="Esquema trasero ${escapeHtml(entry && entry.commercialName ? entry.commercialName : '')}">
        <rect x="7" y="5" width="64" height="128" rx="10" fill="${chassisFill}" stroke="#94A3B8" stroke-width="1.8"/>
        ${cameraSvg}
        ${fpSvg}
        ${portSvg}
      </svg>
    `;
  }

  function renderModelCatalogCardsHtml(entries, buttonLabel) {
    if (!entries || !entries.length) {
      return `
        <div class="card stack" style="text-align:center;">
          <div style="font-weight:800;">No encontramos ese código en el catálogo offline.</div>
          <div class="muted">Prueba sin sufijos finales o cambia a la pestaña "Por Foto (IA)" para identificarlo visualmente.</div>
          <button type="button" class="btn btn-outline-primary" id="model-id-switch-photo-btn">✨ Probar Identificar por Foto (IA)</button>
        </div>
      `;
    }
    return entries
      .map(
        (entry, idx) => `
      <div class="model-id-card stack">
        <div class="card-header-row" style="gap:8px;flex-wrap:wrap;">
          <span class="badge badge-diagnostico">${escapeHtml(entry.brandLabel)}</span>
          <span class="model-tech-code-pill">${escapeHtml(entry.technicalCode)}</span>
        </div>
        <div style="font-weight:800;font-size:1rem;color:var(--ink);">${escapeHtml(entry.commercialName)}</div>
        <div class="model-visual-spec-box">
          <div class="model-back-svg-wrap">
            ${renderPhoneBackSvgHtml(entry)}
          </div>
          <div class="model-spec-lines">
            <div class="model-spec-heading">${escapeHtml(entry.cameraLayoutLabel || 'Módulo trasero')}</div>
            <div class="model-spec-row"><span>Cámaras:</span><strong>${escapeHtml(entry.cameraCountLabel || '-')}</strong></div>
            <div class="model-spec-row"><span>Pantalla:</span><strong>${escapeHtml(entry.screenInches || '-')}</strong></div>
            <div class="model-spec-row"><span>Conector:</span><strong>${escapeHtml(entry.connectorType || '-')}</strong></div>
            <div class="model-spec-row"><span>Huella:</span><strong>${escapeHtml(entry.fingerprintLocation || '-')}</strong></div>
            <div class="model-spec-row"><span>Red:</span><strong>${escapeHtml(entry.networkVariants || '-')}</strong></div>
          </div>
        </div>
        ${entry.variantNote ? `<div class="muted" style="font-size:0.82rem;">${escapeHtml(entry.variantNote)}</div>` : ''}
        <a
          class="btn btn-outline-primary btn-full"
          href="${escapeHtml(buildModelRealPhotoSearchUrl(entry))}"
          target="_blank"
          rel="noopener noreferrer"
          data-view-real-photos="${idx}"
        >
          🖼️ Ver fotos reales
        </a>
        <button type="button" class="btn btn-primary btn-full" data-use-tech-model="${idx}">
          ➕ ${escapeHtml(buttonLabel)}
        </button>
      </div>
    `
      )
      .join('');
  }

  function renderModelIdentifierPanelHtml(buttonLabel) {
    const apiKey = loadGeminiPhotoApiKey();
    const filteredModels = searchModelCatalog(ui.modelIdCodeSearch, ui.modelIdBrand);
    return `
      <div class="stack">
        <div class="card frp-hero-card stack" id="model-identifier-hero-card">
          <div>
            <div class="section-title" style="color:#1E3A8A;">🔎 Identificador de Modelo</div>
            <div class="muted">Busca por código técnico con vista previa trasera y ficha técnica o analiza una foto del equipo con Gemini IA.</div>
          </div>
          <div class="segmented" style="width:100%;display:grid;grid-template-columns:1fr 1fr;">
            <button type="button" class="segmented-btn ${ui.modelIdInnerTab !== 'photo' ? 'active' : ''}" data-model-id-inner="code">🔍 Por Código</button>
            <button type="button" class="segmented-btn ${ui.modelIdInnerTab === 'photo' ? 'active' : ''}" data-model-id-inner="photo">✨ Por Foto (IA)</button>
          </div>
        </div>

        ${
          ui.modelIdInnerTab === 'photo'
            ? `
          ${
            !apiKey
              ? `
            <div class="card stack" id="model-id-missing-key-card" style="background:#FFFBEB;border-color:#F59E0B;">
              <div style="font-weight:800;color:#78350F;">⚠️ Falta configurar tu API Key de Gemini</div>
              <div style="font-size:0.84rem;color:#78350F;">
                Para analizar fotos con Gemini IA (autodetección de modelos activos), pega tu clave gratuita de Google AI Studio en <strong>Ajustes → API Key Gemini (Identificador por Foto)</strong>.
              </div>
              <div class="grid-2">
                <button type="button" class="btn btn-primary" id="model-id-go-settings-btn">⚙️ Ir a Ajustes</button>
                <a class="btn btn-outline-primary" href="${escapeHtml(GOOGLE_AI_STUDIO_APIKEY_URL)}" target="_blank" rel="noopener noreferrer">🔗 Obtener clave gratis</a>
              </div>
            </div>
          `
              : ''
          }
          <div class="card stack">
            <div style="font-weight:800;">Saca o sube una foto clara del equipo (módulo de cámaras, tapa o marco)</div>
            <div class="grid-2">
              <label class="btn btn-primary" style="cursor:pointer;">
                📷 Tomar foto
                <input type="file" id="model-photo-camera-input" accept="image/*" capture="environment" style="display:none;" />
              </label>
              <label class="btn btn-outline-primary" style="cursor:pointer;">
                🖼️ Galería
                <input type="file" id="model-photo-gallery-input" accept="image/*" style="display:none;" />
              </label>
            </div>
            ${
              ui.modelIdPhotoPreviewUrl
                ? `
              <div class="model-photo-preview-wrap">
                <img src="${escapeHtml(ui.modelIdPhotoPreviewUrl)}" alt="Foto del equipo a identificar" class="model-photo-preview-img" />
              </div>
              <button type="button" class="btn btn-emerald btn-full" id="model-id-analyze-photo-btn" ${ui.modelIdAiBusy ? 'disabled' : ''}>
                ${ui.modelIdAiBusy ? '⏳ Analizando con Gemini IA...' : '✨ Identificar modelo con IA'}
              </button>
            `
                : ''
            }
          </div>

          ${
            ui.modelIdAiBusy
              ? `<div class="sync-feedback">⏳ Detectando modelo activo de Gemini Vision y analizando foto...</div>`
              : ui.modelIdAiError
                ? `<div class="sync-feedback sync-feedback-err stack" style="gap:8px;">
                     <div>${escapeHtml(ui.modelIdAiError)}</div>
                     ${ui.modelIdAiMissingKey ? '<button type="button" class="btn btn-primary btn-compact" id="model-id-err-settings-btn">⚙️ Configurar API Key en Ajustes</button>' : ''}
                   </div>`
                : ui.modelIdAiResults && ui.modelIdAiResults.length
                  ? `
                <div style="font-weight:800;">Top ${ui.modelIdAiResults.length} modelos probables (verifica los detalles visuales):</div>
                <div class="stack">
                  ${ui.modelIdAiResults
                    .map(
                      (c, idx) => `
                    <div class="model-id-card stack" style="${idx === 0 ? 'border-color:var(--emerald);' : ''}">
                      <div class="card-header-row" style="gap:8px;flex-wrap:wrap;">
                        <span class="badge ${idx === 0 ? 'badge-listo' : 'badge-diagnostico'}">#${idx + 1} · ${escapeHtml(c.brand)} (${escapeHtml(c.confidence)})</span>
                        <span class="model-tech-code-pill">${escapeHtml(c.technicalCode)}</span>
                      </div>
                      <div style="font-weight:800;font-size:1rem;color:var(--ink);">📱 ${escapeHtml(c.commercialName)}</div>
                      <div class="muted" style="font-size:0.83rem;">Cómo confirmarlo: ${escapeHtml(c.visualCues)}</div>
                      <button type="button" class="btn ${idx === 0 ? 'btn-emerald' : 'btn-primary'} btn-full" data-use-ai-model="${idx}">
                        ➕ ${escapeHtml(buttonLabel)}
                      </button>
                    </div>
                  `
                    )
                    .join('')}
                </div>
              `
                  : ''
          }
        `
            : `
          <div class="card stack">
            <input
              type="search"
              id="model-id-code-search"
              class="input"
              placeholder="Código técnico o modelo (ej. SM-A145M, SM-S711B, XT2235-2, 23129, A2633...)"
              value="${escapeHtml(ui.modelIdCodeSearch)}"
            />
            <div class="chip-row">
              <button type="button" class="filter-chip ${ui.modelIdBrand === 'ALL' ? 'active' : ''}" data-model-brand="ALL">
                Todas (${searchModelCatalog(ui.modelIdCodeSearch, 'ALL').length})
              </button>
              ${MODEL_TECH_BRANDS.map(
                (b) =>
                  `<button type="button" class="filter-chip ${ui.modelIdBrand === b.id ? 'active' : ''}" data-model-brand="${b.id}">${escapeHtml(b.label)}</button>`
              ).join('')}
            </div>
            <div class="muted" id="model-id-results-count">${filteredModels.length} modelo(s) en catálogo offline (sin guiones ni mayúsculas requeridas)</div>
          </div>
          <div class="stack" id="model-id-catalog-results">
            ${renderModelCatalogCardsHtml(filteredModels, buttonLabel)}
          </div>
        `
        }
      </div>
    `;
  }

  function compressImageFileToJpegBase64(file, maxDim = 1024, quality = 0.78) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onerror = () => reject(new Error('No se pudo leer la foto seleccionada.'));
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error('El archivo seleccionado no es una imagen válida.'));
        img.onload = () => {
          let w = img.naturalWidth || img.width || 800;
          let h = img.naturalHeight || img.height || 600;
          if (w > maxDim || h > maxDim) {
            const ratio = Math.min(maxDim / w, maxDim / h);
            w = Math.max(1, Math.round(w * ratio));
            h = Math.max(1, Math.round(h * ratio));
          }
          const canvas = document.createElement('canvas');
          canvas.width = w;
          canvas.height = h;
          const ctx = canvas.getContext('2d');
          ctx.drawImage(img, 0, 0, w, h);
          const dataUrl = canvas.toDataURL('image/jpeg', quality);
          const base64 = dataUrl.replace(/^data:image\/jpeg;base64,/i, '');
          resolve({ dataUrl, base64 });
        };
        img.src = String(reader.result || '');
      };
      reader.readAsDataURL(file);
    });
  }

  function buildGeminiListModelsUrl(apiKey) {
    const encodedKey = encodeURIComponent(String(apiKey || '').trim());
    return `https://generativelanguage.googleapis.com/v1beta/models?key=${encodedKey}`;
  }

  function isGeminiVisionGenerateModel(modelId, supportedMethods) {
    const methods = Array.isArray(supportedMethods) ? supportedMethods : [];
    const supportsGen = methods.some((m) => String(m || '').toLowerCase() === 'generatecontent');
    if (!supportsGen) return false;
    const id = String(modelId || '').trim().toLowerCase().replace(/^models\//, '');
    if (!id.includes('gemini')) return false;
    const excluded = ['embedding', 'aqa', 'imagen', 'veo', 'tts', 'native-audio', 'lyria', 'robotics', 'bisect'];
    if (excluded.some((k) => id.includes(k))) return false;
    if ((id === 'gemini-pro' || id.startsWith('gemini-1.0')) && !id.includes('vision')) return false;
    return (
      id.includes('2.5') ||
      id.includes('2.0') ||
      id.includes('1.5') ||
      id.includes('3.') ||
      id.includes('4.') ||
      id.includes('flash') ||
      id.includes('vision') ||
      id.includes('latest')
    );
  }

  function geminiModelRankScore(modelId) {
    const id = String(modelId || '').trim().toLowerCase().replace(/^models\//, '');
    if (id === 'gemini-2.5-flash') return 0;
    if (id.startsWith('gemini-2.5-flash') && !id.includes('lite')) return 1;
    if (id === 'gemini-2.5-flash-lite') return 2;
    if (id.startsWith('gemini-2.5-flash-lite')) return 3;
    if (id === 'gemini-2.0-flash') return 4;
    if (id.startsWith('gemini-2.0-flash') && !id.includes('lite')) return 5;
    if (id.startsWith('gemini-2.0-flash-lite')) return 6;
    if (id === 'gemini-1.5-flash' || id === 'gemini-1.5-flash-latest') return 7;
    if (id.startsWith('gemini-1.5-flash')) return 8;
    if (id === 'gemini-flash-latest') return 9;
    if (id.includes('flash')) return 10;
    if (id.includes('pro')) return 11;
    return 20;
  }

  function selectOrderedGeminiVisionModels(listResponse) {
    const models = listResponse && Array.isArray(listResponse.models) ? listResponse.models : [];
    const eligible = [];
    const seen = new Set();
    models.forEach((m) => {
      const cleanId = String((m && m.name) || '')
        .trim()
        .replace(/^models\//, '');
      if (!cleanId || seen.has(cleanId)) return;
      if (!isGeminiVisionGenerateModel(cleanId, m && m.supportedGenerationMethods)) return;
      seen.add(cleanId);
      eligible.push(cleanId);
    });
    return eligible.sort((a, b) => {
      const diff = geminiModelRankScore(a) - geminiModelRankScore(b);
      if (diff !== 0) return diff;
      if (a.length !== b.length) return a.length - b.length;
      return a.localeCompare(b);
    });
  }

  function buildGeminiPhotoGenerateContentUrls(apiKey, modelIds) {
    const encodedKey = encodeURIComponent(String(apiKey || '').trim());
    const models =
      Array.isArray(modelIds) && modelIds.length
        ? modelIds
        : GEMINI_FALLBACK_DEFAULT_MODELS;
    return models.map(
      (model) =>
        `https://generativelanguage.googleapis.com/v1beta/models/${String(model).replace(/^models\//, '')}:generateContent?key=${encodedKey}`
    );
  }

  async function requestGeminiPhotoWithFallback(fetchFn, apiKey, requestBody, options = {}) {
    let discoveredModels = null;
    if (!options.skipDiscovery) {
      const listUrl = options.listModelsUrl || buildGeminiListModelsUrl(apiKey);
      try {
        const listRes = await fetchFn(listUrl, { method: 'GET' });
        const listData = await listRes.json().catch(() => ({}));
        if (!listRes.ok) {
          if (listRes.status === 400 || listRes.status === 401 || listRes.status === 403 || listRes.status === 429) {
            return { res: listRes, data: listData };
          }
        } else {
          const ordered = selectOrderedGeminiVisionModels(listData);
          if (ordered.length) {
            discoveredModels = ordered;
          }
        }
      } catch (_err) {
        // Fallback to default model order if ListModels fails transiently
      }
    }

    const urls = buildGeminiPhotoGenerateContentUrls(
      apiKey,
      discoveredModels || GEMINI_FALLBACK_DEFAULT_MODELS
    );
    let lastRes = null;
    let lastData = {};
    for (let i = 0; i < urls.length; i += 1) {
      const res = await fetchFn(urls[i], {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(requestBody)
      });
      const data = await res.json().catch(() => ({}));
      lastRes = res;
      lastData = data;
      if (res.status === 404 && i < urls.length - 1) {
        continue;
      }
      return { res, data };
    }
    return { res: lastRes, data: lastData };
  }

  async function identifyDeviceModelWithGemini(base64Jpeg, rerenderFn) {
    const apiKey = loadGeminiPhotoApiKey();
    if (!apiKey) {
      ui.modelIdAiBusy = false;
      ui.modelIdAiMissingKey = true;
      ui.modelIdAiError = 'Configura tu API Key gratuita de Gemini en Ajustes para analizar fotos.';
      ui.modelIdAiResults = [];
      rerenderFn();
      return;
    }

    ui.modelIdAiBusy = true;
    ui.modelIdAiMissingKey = false;
    ui.modelIdAiError = '';
    ui.modelIdAiResults = [];
    rerenderFn();

    try {
      const { res, data } = await requestGeminiPhotoWithFallback(fetch, apiKey, {
        contents: [
          {
            parts: [
              { text: GEMINI_MODEL_IDENTIFY_PROMPT },
              { inline_data: { mime_type: 'image/jpeg', data: base64Jpeg } }
            ]
          }
        ],
        generationConfig: {
          responseMimeType: 'application/json',
          temperature: 0.2
        }
      });
      if (!res.ok) {
        const msg = (data && data.error && data.error.message) || `HTTP ${res.status}`;
        const isKeyErr = res.status === 400 || res.status === 401 || res.status === 403;
        ui.modelIdAiBusy = false;
        ui.modelIdAiMissingKey = isKeyErr;
        ui.modelIdAiError =
          res.status === 429
            ? 'Se alcanzó el límite temporal gratuito de Gemini. Intenta nuevamente en unos segundos.'
            : isKeyErr
              ? `API Key de Gemini inválida o sin permisos (${msg}). Verifícala en Ajustes.`
              : `No se pudo consultar Gemini (${msg}).`;
        rerenderFn();
        return;
      }

      const rawText =
        data &&
        data.candidates &&
        data.candidates[0] &&
        data.candidates[0].content &&
        Array.isArray(data.candidates[0].content.parts)
          ? (data.candidates[0].content.parts.find((p) => p && p.text) || {}).text || ''
          : '';
      const models = parseGeminiModelCandidates(rawText);
      ui.modelIdAiBusy = false;
      if (!models.length) {
        ui.modelIdAiError = 'Gemini no devolvió modelos reconocibles para esta foto. Intenta con más luz o enfocando las cámaras.';
        ui.modelIdAiResults = [];
      } else {
        ui.modelIdAiError = '';
        ui.modelIdAiResults = models;
      }
    } catch (err) {
      ui.modelIdAiBusy = false;
      ui.modelIdAiError = `Error de conexión al analizar la foto: ${(err && err.message) || 'verifica tu internet'}`;
    }
    rerenderFn();
  }

  function bindModelIdentifierEvents(rootEl, buttonLabel, onUseModel, rerenderFn, onNavigateSettings) {
    if (!rootEl) return;

    const bindCatalogActions = () => {
      const list = searchModelCatalog(ui.modelIdCodeSearch, ui.modelIdBrand);
      rootEl.querySelectorAll('[data-use-tech-model]').forEach((btn) =>
        btn.addEventListener('click', () => {
          const entry = list[Number(btn.getAttribute('data-use-tech-model'))];
          if (entry && typeof onUseModel === 'function') {
            onUseModel(entry.commercialName);
          }
        })
      );
      const switchPhotoBtn = rootEl.querySelector('#model-id-switch-photo-btn');
      if (switchPhotoBtn) {
        switchPhotoBtn.addEventListener('click', () => {
          ui.modelIdInnerTab = 'photo';
          rerenderFn();
        });
      }
    };

    rootEl.querySelectorAll('[data-model-id-inner]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.modelIdInnerTab = b.getAttribute('data-model-id-inner') || 'code';
        rerenderFn();
      })
    );

    const searchEl = rootEl.querySelector('#model-id-code-search');
    if (searchEl) {
      searchEl.addEventListener('input', (e) => {
        ui.modelIdCodeSearch = e.target.value;
        const filtered = searchModelCatalog(ui.modelIdCodeSearch, ui.modelIdBrand);
        const resultsEl = rootEl.querySelector('#model-id-catalog-results');
        const countEl = rootEl.querySelector('#model-id-results-count');
        if (resultsEl) {
          resultsEl.innerHTML = renderModelCatalogCardsHtml(filtered, buttonLabel);
          bindCatalogActions();
        }
        if (countEl) {
          countEl.textContent = `${filtered.length} modelo(s) en catálogo offline (sin guiones ni mayúsculas requeridas)`;
        }
      });
    }

    rootEl.querySelectorAll('[data-model-brand]').forEach((b) =>
      b.addEventListener('click', () => {
        const picked = b.getAttribute('data-model-brand') || 'ALL';
        ui.modelIdBrand = ui.modelIdBrand === picked && picked !== 'ALL' ? 'ALL' : picked;
        rerenderFn();
      })
    );

    bindCatalogActions();

    const goSettings = () => {
      if (typeof onNavigateSettings === 'function') {
        onNavigateSettings();
      } else {
        switchNav('settings');
      }
    };
    const goSettingsBtn = rootEl.querySelector('#model-id-go-settings-btn');
    if (goSettingsBtn) goSettingsBtn.addEventListener('click', goSettings);
    const errSettingsBtn = rootEl.querySelector('#model-id-err-settings-btn');
    if (errSettingsBtn) errSettingsBtn.addEventListener('click', goSettings);

    const handleFilePicked = async (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      try {
        const { dataUrl, base64 } = await compressImageFileToJpegBase64(file);
        ui.modelIdPhotoPreviewUrl = dataUrl;
        ui.modelIdPhotoBase64 = base64;
        ui.modelIdAiError = '';
        ui.modelIdAiMissingKey = false;
        ui.modelIdAiResults = [];
        if (loadGeminiPhotoApiKey()) {
          await identifyDeviceModelWithGemini(base64, rerenderFn);
        } else {
          rerenderFn();
        }
      } catch (err) {
        showToast((err && err.message) || 'No se pudo procesar la imagen.', 'error');
      }
      e.target.value = '';
    };

    const cameraInput = rootEl.querySelector('#model-photo-camera-input');
    if (cameraInput) cameraInput.addEventListener('change', handleFilePicked);
    const galleryInput = rootEl.querySelector('#model-photo-gallery-input');
    if (galleryInput) galleryInput.addEventListener('change', handleFilePicked);

    const analyzeBtn = rootEl.querySelector('#model-id-analyze-photo-btn');
    if (analyzeBtn) {
      analyzeBtn.addEventListener('click', () => {
        if (!ui.modelIdPhotoBase64) return;
        identifyDeviceModelWithGemini(ui.modelIdPhotoBase64, rerenderFn);
      });
    }

    rootEl.querySelectorAll('[data-use-ai-model]').forEach((btn) =>
      btn.addEventListener('click', () => {
        const item = (ui.modelIdAiResults || [])[Number(btn.getAttribute('data-use-ai-model'))];
        if (item && typeof onUseModel === 'function') {
          onUseModel(item.commercialName);
        }
      })
    );
  }

  function openModelIdentifierModal(onSelectModel) {
    openModal('¿No sabés el modelo?', '<div id="model-id-modal-shell"></div>', (bodyEl) => {
      const shell = bodyEl.querySelector('#model-id-modal-shell') || bodyEl;
      function paintModal() {
        shell.innerHTML = renderModelIdentifierPanelHtml('Usar este modelo');
        bindModelIdentifierEvents(
          shell,
          'Usar este modelo',
          (chosen) => {
            closeModal();
            if (typeof onSelectModel === 'function') onSelectModel(chosen);
          },
          paintModal,
          () => {
            closeModal();
            switchNav('settings');
          }
        );
      }
      paintModal();
    });
  }

  function renderGuides(container) {
    const guides = window.TALLERFIX_DIAGNOSTIC_GUIDES || [];
    const q = ui.guideSearch.trim().toLowerCase();
    const visibleGuides = guides.filter(
      (g) => !q || g.title.toLowerCase().includes(q) || g.subtitle.toLowerCase().includes(q)
    );
    const active = guides.find((g) => g.id === ui.activeGuideId) || visibleGuides[0] || guides[0];
    const progress = (state.guideProgress && state.guideProgress[active.id]) || [];

    container.innerHTML = `
      <div class="stack">
        <div class="segmented" style="width:100%;display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:4px;">
          <button type="button" class="segmented-btn ${ui.guidesSubTab === 'diagnostics' ? 'active' : ''}" data-guides-subtab="diagnostics">💡 Guías (${guides.length})</button>
          <button type="button" class="segmented-btn ${ui.guidesSubTab === 'frp' ? 'active' : ''}" data-guides-subtab="frp">🔐 Recup. FRP</button>
          <button type="button" class="segmented-btn ${ui.guidesSubTab === 'codes_imei' ? 'active' : ''}" data-guides-subtab="codes_imei">📟 Códigos/IMEI</button>
          <button type="button" class="segmented-btn ${ui.guidesSubTab === 'model_id' ? 'active' : ''}" data-guides-subtab="model_id">🔎 Identificar Modelo</button>
          <button type="button" class="segmented-btn ${ui.guidesSubTab === 'ai_assistant' ? 'active' : ''}" data-guides-subtab="ai_assistant" style="grid-column:1 / -1;">✨ Asistente Técnico IA (Diagnóstico y WhatsApp)</button>
        </div>

        <div class="card card-header-row">
          <div>
            <div class="section-title">🛠️ Test de Hardware</div>
            <div class="muted">Prueba pantalla (RGB), táctil 6×10, vibración, parlante 1kHz y micrófono.</div>
          </div>
          <button type="button" class="btn btn-primary" id="open-hardware-test-hub-btn">Abrir Tests</button>
        </div>

        ${
          ui.guidesSubTab === 'frp'
            ? renderFrpRecoverySection()
            : ui.guidesSubTab === 'codes_imei'
              ? renderSecretCodesAndImeiSection()
              : ui.guidesSubTab === 'model_id'
                ? `<div id="guides-model-id-shell">${renderModelIdentifierPanelHtml('Usar en Nueva Orden')}</div>`
                : ui.guidesSubTab === 'ai_assistant'
                  ? renderAiAssistantSectionHtml()
                  : `
        <div class="card stack">
          <div class="card-header-row">
            <div>
              <div class="section-title">Asistente de Diagnóstico Técnico (Offline)</div>
              <div class="muted">${guides.length} categorías completas con mediciones, herramientas y paso a paso</div>
            </div>
            <span class="badge badge-listo">100% Offline</span>
          </div>
          <input type="search" id="guide-search" class="input" placeholder="Buscar falla (batería, mojado, glass, microsoldadura, cuenta google...)" value="${escapeHtml(ui.guideSearch)}" />
          <div class="chip-row">
            ${visibleGuides
              .map(
                (g) => `<button type="button" class="filter-chip ${active && g.id === active.id ? 'active' : ''}" data-guide-id="${g.id}">${escapeHtml(g.shortTitle)}</button>`
              )
              .join('')}
          </div>
        </div>

        ${
          active
            ? `
          ${
            active.id === 'SOFTWARE_FLASH'
              ? `<div class="card frp-hero-card stack">
                   <div class="card-header-row">
                     <div>
                       <div class="section-title" style="color:#1E3A8A;">🔐 Recuperación de Cuenta Google / iCloud (FRP)</div>
                       <div class="muted">Asistente interactivo de 4 pasos legítimos (PIN anterior, recuperación SMS, alerta 24h y soporte oficial).</div>
                     </div>
                   </div>
                   <button type="button" class="btn btn-primary btn-full" id="open-frp-from-software-btn">Abrir Asistente de Recuperación (4 pasos)</button>
                 </div>`
              : ''
          }
          <div class="card stack">
            <div>
              <h2 class="section-title" style="font-size:1.15rem;">${escapeHtml(active.title)}</h2>
              <div class="muted">${escapeHtml(active.subtitle)}</div>
            </div>

            ${active.urgentWarning ? `<div class="warning-box">⚠️ ${escapeHtml(active.urgentWarning)}</div>` : ''}

            <div class="card-subtle">
              <div class="form-label">A) Posibles causas</div>
              <ul style="margin:6px 0 0;padding-left:18px;">
                ${active.possibleCauses.map((c) => `<li>${escapeHtml(c)}</li>`).join('')}
              </ul>
            </div>

            <div class="card-subtle">
              <div class="form-label">B) Qué medir y cómo diagnosticar</div>
              <ul style="margin:6px 0 0;padding-left:18px;">
                ${active.measurementAndDiagnosis.map((m) => `<li>${escapeHtml(m)}</li>`).join('')}
              </ul>
            </div>

            <div class="card-subtle">
              <div class="form-label">C) Herramientas necesarias</div>
              <div class="chip-row" style="margin-top:6px;">
                ${active.requiredTools.map((t) => `<span class="tag-pill tag-BLUE">${escapeHtml(t)}</span>`).join('')}
              </div>
            </div>

            <div class="card-subtle stack">
              <div class="card-header-row">
                <div class="form-label">D) Paso a paso seguro (toca para marcar avance)</div>
                <button type="button" class="btn btn-outline btn-compact" id="guide-reset-steps">Reiniciar</button>
              </div>
              ${active.safeStepByStep
                .map((step, idx) => {
                  const done = progress.includes(idx);
                  return `
                    <button type="button" class="check-tile ${done ? 'state-FUNCIONA' : 'state-SIN_PROBAR'}" data-guide-step="${idx}" style="justify-content:flex-start;">
                      <span>${done ? '✅' : '⬜'}</span>
                      <span style="font-weight:600;text-align:left;">${idx + 1}. ${escapeHtml(step)}</span>
                    </button>
                  `;
                })
                .join('')}
            </div>
          </div>
        `
            : ''
        }
        `
        }
      </div>
    `;

    const hwHubBtn = document.getElementById('open-hardware-test-hub-btn');
    if (hwHubBtn) hwHubBtn.addEventListener('click', openHardwareTestHubModal);

    container.querySelectorAll('[data-guides-subtab]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.guidesSubTab = b.getAttribute('data-guides-subtab');
        renderGuides(container);
      })
    );

    if (ui.guidesSubTab === 'frp') {
      const frequentClients = extractFrequentClients(state.orders).slice(0, 4);
      container.querySelectorAll('[data-frp-step]').forEach((b) =>
        b.addEventListener('click', () => {
          ui.frpStepIndex = Number(b.getAttribute('data-frp-step'));
          renderGuides(container);
        })
      );

      const doneToggle = document.getElementById('frp-step-done-toggle');
      if (doneToggle) {
        doneToggle.addEventListener('change', (e) => {
          const curStepNum = FRP_RECOVERY_STEPS[ui.frpStepIndex || 0].stepNumber;
          if (!Array.isArray(ui.frpCompletedSteps)) ui.frpCompletedSteps = [];
          if (e.target.checked && !ui.frpCompletedSteps.includes(curStepNum)) {
            ui.frpCompletedSteps.push(curStepNum);
          } else if (!e.target.checked) {
            ui.frpCompletedSteps = ui.frpCompletedSteps.filter((n) => n !== curStepNum);
          }
          renderGuides(container);
        });
      }

      const phoneEl = document.getElementById('frp-client-phone');
      if (phoneEl) {
        phoneEl.addEventListener('input', (e) => {
          ui.frpWhatsappPhone = e.target.value;
        });
      }

      container.querySelectorAll('[data-frp-pick-client]').forEach((b) =>
        b.addEventListener('click', () => {
          const picked = frequentClients[Number(b.getAttribute('data-frp-pick-client'))];
          if (picked) {
            ui.frpWhatsappPhone = picked.clientPhone || '';
            ui.frpClientName = picked.clientName || '';
            renderGuides(container);
          }
        })
      );

      const sendWaBtn = document.getElementById('frp-send-wa-btn');
      if (sendWaBtn) {
        sendWaBtn.addEventListener('click', () => {
          const msg = buildRecoveryWhatsAppMessage(ui.frpClientName, ui.frpDeviceModel);
          const phone = formatearTelefonoWhatsApp(ui.frpWhatsappPhone);
          const url = phone
            ? `https://api.whatsapp.com/send?phone=${encodeURIComponent(phone)}&text=${encodeURIComponent(msg)}`
            : `https://api.whatsapp.com/send?text=${encodeURIComponent(msg)}`;
          window.open(url, '_blank', 'noopener,noreferrer');
        });
      }

      const prevBtn = document.getElementById('frp-prev-btn');
      if (prevBtn) {
        prevBtn.addEventListener('click', () => {
          ui.frpStepIndex = Math.max(0, (ui.frpStepIndex || 0) - 1);
          renderGuides(container);
        });
      }

      const nextBtn = document.getElementById('frp-next-btn');
      if (nextBtn) {
        nextBtn.addEventListener('click', () => {
          const curNum = FRP_RECOVERY_STEPS[ui.frpStepIndex || 0].stepNumber;
          if (!ui.frpCompletedSteps.includes(curNum)) ui.frpCompletedSteps.push(curNum);
          ui.frpStepIndex = Math.min(FRP_RECOVERY_STEPS.length - 1, (ui.frpStepIndex || 0) + 1);
          renderGuides(container);
        });
      }

      const finishBtn = document.getElementById('frp-finish-btn');
      if (finishBtn) {
        finishBtn.addEventListener('click', () => {
          const curNum = FRP_RECOVERY_STEPS[ui.frpStepIndex || 0].stepNumber;
          if (!ui.frpCompletedSteps.includes(curNum)) ui.frpCompletedSteps.push(curNum);
          showToast('Guía de recuperación FRP completada.', 'success');
          renderGuides(container);
        });
      }
      return;
    }

    if (ui.guidesSubTab === 'codes_imei') {
      const bindSecretCopyButtons = () => {
        container.querySelectorAll('[data-copy-secret-code]').forEach((btn) =>
          btn.addEventListener('click', () => {
            const code = btn.getAttribute('data-copy-secret-code') || '';
            copyTextToClipboard(code, `Código ${code} copiado al portapapeles`);
          })
        );
      };

      container.querySelectorAll('[data-codes-inner]').forEach((b) =>
        b.addEventListener('click', () => {
          ui.codesImeiInnerTab = b.getAttribute('data-codes-inner') || 'codes';
          renderGuides(container);
        })
      );

      const secretSearchEl = document.getElementById('secret-codes-search');
      if (secretSearchEl) {
        secretSearchEl.addEventListener('input', (e) => {
          ui.secretCodeSearch = e.target.value;
          const resultsEl = document.getElementById('secret-codes-results');
          const countEl = document.getElementById('secret-codes-count');
          const filtered = filterSecretCodes(ui.secretCodeSearch, ui.secretCodeBrand);
          if (resultsEl) {
            resultsEl.innerHTML = renderSecretCodeCardsHtml(filtered);
            bindSecretCopyButtons();
          }
          if (countEl) countEl.textContent = `${filtered.length} código(s) encontrado(s)`;
        });
      }

      container.querySelectorAll('[data-secret-brand]').forEach((b) =>
        b.addEventListener('click', () => {
          const picked = b.getAttribute('data-secret-brand') || 'ALL';
          ui.secretCodeBrand = ui.secretCodeBrand === picked && picked !== 'ALL' ? 'ALL' : picked;
          renderGuides(container);
        })
      );

      bindSecretCopyButtons();

      const imeiInputEl = document.getElementById('imei-enacom-input');
      const statusBoxEl = document.getElementById('imei-luhn-status-box');
      if (imeiInputEl) {
        imeiInputEl.addEventListener('input', (e) => {
          const cleaned = sanitizeImeiDigits(e.target.value).slice(0, 15);
          ui.imeiCheckInput = cleaned;
          if (e.target.value !== cleaned) e.target.value = cleaned;
          if (statusBoxEl) {
            statusBoxEl.innerHTML = renderImeiLuhnStatusHtml(validateImeiLuhn(cleaned));
          }
        });
      }

      const pasteClipBtn = document.getElementById('imei-paste-clip-btn');
      if (pasteClipBtn) {
        pasteClipBtn.addEventListener('click', async () => {
          try {
            if (!navigator.clipboard || !navigator.clipboard.readText) {
              showToast('Pega el IMEI manualmente en el cuadro de texto.', 'info');
              return;
            }
            const clip = await navigator.clipboard.readText();
            const digits = sanitizeImeiDigits(clip).slice(0, 15);
            if (!digits) {
              showToast('No se encontraron dígitos de IMEI en el portapapeles.', 'error');
              return;
            }
            ui.imeiCheckInput = digits;
            renderGuides(container);
          } catch (_err) {
            showToast('No se pudo leer el portapapeles; pégalo en el campo IMEI.', 'info');
          }
        });
      }

      const pickOrderBtn = document.getElementById('imei-pick-order-btn');
      if (pickOrderBtn) {
        pickOrderBtn.addEventListener('click', () => {
          const candidates = [];
          (state.orders || []).forEach((order) => {
            const combined = `${order.deviceModel || ''} ${order.reportedIssue || ''} ${order.repairNotes || ''}`;
            const imeis = extractImeisFromText(combined);
            imeis.forEach((imei) => candidates.push({ order, imei }));
          });
          const modalHtml = !candidates.length
            ? `<div class="muted" style="line-height:1.5;">No se detectaron números de 15 dígitos en las notas de tus órdenes. Escribe el IMEI o pégalo desde el portapapeles.</div>`
            : `<div class="stack" style="gap:8px;">
                 ${candidates
                   .map(
                     (c, i) => `
                   <button type="button" class="btn btn-outline" data-pick-imei-idx="${i}" style="text-align:left;justify-content:flex-start;flex-direction:column;align-items:flex-start;gap:2px;">
                     <span style="font-family:var(--font-mono);font-weight:800;color:var(--primary);">${escapeHtml(c.imei)}</span>
                     <span class="muted" style="font-size:0.78rem;">${escapeHtml(c.order.orderCode)} · ${escapeHtml(c.order.deviceModel)} (${escapeHtml(c.order.clientName)})</span>
                   </button>`
                   )
                   .join('')}
               </div>`;
          openModal('IMEIs encontrados en órdenes', modalHtml, () => {
            document.querySelectorAll('[data-pick-imei-idx]').forEach((btn) => {
              btn.addEventListener('click', () => {
                const picked = candidates[Number(btn.getAttribute('data-pick-imei-idx'))];
                if (picked) {
                  ui.imeiCheckInput = picked.imei;
                  closeModal();
                  renderGuides(container);
                }
              });
            });
          });
        });
      }

      const clearImeiBtn = document.getElementById('imei-clear-btn');
      if (clearImeiBtn) {
        clearImeiBtn.addEventListener('click', () => {
          ui.imeiCheckInput = '';
          renderGuides(container);
        });
      }

      const enacomBtn = document.getElementById('imei-open-enacom-btn');
      if (enacomBtn) {
        enacomBtn.addEventListener('click', () => {
          const digits = sanitizeImeiDigits(ui.imeiCheckInput);
          if (digits) {
            copyTextToClipboard(digits, `IMEI ${digits} copiado. Abriendo ENACOM...`);
          } else {
            showToast('Abriendo portal oficial de ENACOM...', 'info');
          }
          window.open(ENACOM_OFFICIAL_URL, '_blank', 'noopener,noreferrer');
        });
      }
      return;
    }

    if (ui.guidesSubTab === 'model_id') {
      const shell = document.getElementById('guides-model-id-shell') || container;
      bindModelIdentifierEvents(
        shell,
        'Usar en Nueva Orden',
        (chosenModel) => startNewOrder(null, null, chosenModel),
        () => renderGuides(container),
        () => switchNav('settings')
      );
      return;
    }

    if (ui.guidesSubTab === 'ai_assistant') {
      bindAiAssistantEvents(container);
      return;
    }

    const openFrpFromSoft = document.getElementById('open-frp-from-software-btn');
    if (openFrpFromSoft) {
      openFrpFromSoft.addEventListener('click', () => {
        ui.guidesSubTab = 'frp';
        renderGuides(container);
      });
    }

    const searchInput = document.getElementById('guide-search');
    if (searchInput) {
      searchInput.addEventListener('input', (e) => {
        ui.guideSearch = e.target.value;
        const detected = window.detectDiagnosticCategory ? window.detectDiagnosticCategory(ui.guideSearch) : null;
        if (ui.guideSearch.trim().length > 2 && detected) ui.activeGuideId = detected;
        const pos = e.target.selectionStart;
        renderGuides(container);
        const ref = document.getElementById('guide-search');
        if (ref) {
          ref.focus();
          if (pos != null) ref.setSelectionRange(pos, pos);
        }
      });
    }

    container.querySelectorAll('[data-guide-id]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.activeGuideId = b.getAttribute('data-guide-id');
        renderGuides(container);
      })
    );

    container.querySelectorAll('[data-guide-step]').forEach((b) =>
      b.addEventListener('click', () => {
        const idx = Number(b.getAttribute('data-guide-step'));
        if (!state.guideProgress) state.guideProgress = {};
        const arr = state.guideProgress[active.id] || [];
        const pos = arr.indexOf(idx);
        if (pos >= 0) arr.splice(pos, 1);
        else arr.push(idx);
        state.guideProgress[active.id] = arr;
        saveState();
        renderGuides(container);
      })
    );

    const resetBtn = document.getElementById('guide-reset-steps');
    if (resetBtn) {
      resetBtn.addEventListener('click', () => {
        if (state.guideProgress) state.guideProgress[active.id] = [];
        saveState();
        renderGuides(container);
      });
    }
  }

  function renderAiAssistantSectionHtml() {
    const aiCfg = loadAiEngineSettings();
    const activeBadge = getAiEngineDisplayBadge(aiCfg);
    const quickChips = [
      { label: '⚡ Corto en línea VBAT', prompt: 'El equipo tiene consumo inicial o corto en la línea VBAT. ¿Cómo mido y ubico el componente en corto sin dañar la placa?' },
      { label: '💧 Mojado sin backlight', prompt: 'Equipo mojado: enciende pero queda sin luz de fondo (backlight). ¿Qué líneas, diodo y bobina debo revisar?' },
      { label: '🔌 No carga (0.00A)', prompt: 'Conecto el cargador y marca 0.00A en el tester USB. ¿Paso a paso para medir VBUS, D+/D-, OVP y PMIC?' },
      { label: '📲 Modos EDL / Download / DFU', prompt: '¿Cómo forzar modo Download (Samsung), EDL 9008 (Qualcomm) o DFU (iPhone) paso a paso?' }
    ];

    return `
      <div class="stack">
        <div class="ai-assistant-hero stack" id="ai-assistant-hero-card">
          <div class="card-header-row">
            <div>
              <h2 class="section-title" style="color:#1E3A8A;">🧠 Asistente Técnico IA de Taller</h2>
              <div class="muted">Diagnóstico guiado de fallas y redacción de presupuestos WhatsApp.</div>
            </div>
            <span class="badge badge-diagnostico">${escapeHtml(activeBadge)}</span>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
            <button type="button" class="btn btn-outline-primary btn-compact" id="ai-open-settings-btn">⚙️ Cambiar motor de IA</button>
            <div class="segmented" style="flex:1;min-width:220px;">
              <button type="button" class="segmented-btn ${ui.aiSubMode === 'chat' ? 'active' : ''}" data-ai-submode="chat">🛠️ Diagnóstico IA</button>
              <button type="button" class="segmented-btn ${ui.aiSubMode === 'whatsapp' ? 'active' : ''}" data-ai-submode="whatsapp">💬 Presupuesto WA</button>
            </div>
          </div>
        </div>

        ${
          ui.aiSubMode === 'whatsapp'
            ? `
          <div class="card stack">
            <div class="card-header-row">
              <div>
                <div class="section-title">Redactor de Presupuestos para WhatsApp</div>
                <div class="muted">Genera un mensaje amable listo para enviar al cliente (o prellenado desde una orden).</div>
              </div>
              <button type="button" class="btn btn-outline btn-compact" id="ai-wa-clear-btn">Limpiar</button>
            </div>
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="ai-wa-client">Cliente</label>
                <input id="ai-wa-client" class="input" placeholder="Ej. Juan Pérez" value="${escapeHtml(ui.aiWaClient)}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="ai-wa-phone">WhatsApp (opcional)</label>
                <input id="ai-wa-phone" class="input" placeholder="Ej. 1155667788" value="${escapeHtml(ui.aiWaPhone)}" />
              </div>
            </div>
            <div class="form-group">
              <label class="form-label" for="ai-wa-device">Equipo</label>
              <input id="ai-wa-device" class="input" placeholder="Ej. Samsung Galaxy A54 (5G)" value="${escapeHtml(ui.aiWaDevice)}" />
            </div>
            <div class="form-group">
              <label class="form-label" for="ai-wa-repair">Falla / Trabajo a realizar</label>
              <input id="ai-wa-repair" class="input" placeholder="Ej. Cambio de módulo OLED y limpieza de pin" value="${escapeHtml(ui.aiWaRepair)}" />
            </div>
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="ai-wa-part">Repuesto</label>
                <input id="ai-wa-part" class="input" placeholder="Ej. Módulo OLED original" value="${escapeHtml(ui.aiWaPart)}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="ai-wa-price">Precio total</label>
                <input id="ai-wa-price" class="input" placeholder="Ej. $65.000" value="${escapeHtml(ui.aiWaPrice)}" />
              </div>
            </div>
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="ai-wa-delay">Demora estimada</label>
                <input id="ai-wa-delay" class="input" placeholder="Ej. En el día / 24 hs" value="${escapeHtml(ui.aiWaDelay)}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="ai-wa-warranty">Garantía (días)</label>
                <input id="ai-wa-warranty" class="input" type="number" min="0" value="${escapeHtml(ui.aiWaWarranty)}" />
              </div>
            </div>
            <div class="grid-2">
              <button type="button" class="btn btn-primary" id="ai-wa-generate-btn" ${ui.aiWaBusy ? 'disabled' : ''}>
                ${ui.aiWaBusy ? '⏳ Redactando...' : '✨ Redactar con IA'}
              </button>
              <button type="button" class="btn btn-outline-primary" id="ai-wa-template-btn">⚡ Plantilla rápida</button>
            </div>
            ${ui.aiWaError ? `<div class="warning-box">⚠️ ${escapeHtml(ui.aiWaError)}</div>` : ''}
            ${
              ui.aiWaDraft
                ? `<div class="card-subtle stack">
                     <div class="card-header-row">
                       <span class="meta-item-label">Borrador listo (${escapeHtml(ui.aiWaEngineLabel || activeBadge)})</span>
                       <button type="button" class="btn btn-outline-primary btn-compact" id="ai-wa-copy-btn">📋 Copiar</button>
                     </div>
                     <textarea id="ai-wa-draft-area" class="textarea" rows="6">${escapeHtml(ui.aiWaDraft)}</textarea>
                     <button type="button" class="btn btn-whatsapp btn-full" id="ai-wa-send-btn">💬 Enviar por WhatsApp</button>
                   </div>`
                : ''
            }
          </div>
        `
            : `
          <div class="card stack">
            <div class="card-header-row">
              <div>
                <div class="section-title">Guía Rápida de Diagnóstico (Hardware / Software)</div>
                <div class="muted">Pregunta por cortos, mediciones, fallas de carga, humedad o flasheo.</div>
              </div>
              ${
                ui.aiChatMessages.length
                  ? `<button type="button" class="btn btn-outline btn-compact" id="ai-chat-clear-btn">Limpiar chat</button>`
                  : ''
              }
            </div>
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="ai-chat-device">Equipo (opcional)</label>
                <input id="ai-chat-device" class="input" placeholder="Ej. Moto G54 / iPhone 13" value="${escapeHtml(ui.aiChatDevice)}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="ai-chat-issue">Falla actual (opcional)</label>
                <input id="ai-chat-issue" class="input" placeholder="Ej. No enciende / Mojado" value="${escapeHtml(ui.aiChatIssue)}" />
              </div>
            </div>
            <div class="chip-row">
              ${quickChips
                .map(
                  (c, idx) =>
                    `<button type="button" class="filter-chip" data-ai-quick-idx="${idx}">${escapeHtml(c.label)}</button>`
                )
                .join('')}
            </div>
            ${
              ui.aiChatMessages.length
                ? `<div class="ai-chat-feed">
                     ${ui.aiChatMessages
                       .map(
                         (msg, mIdx) => `
                       <div class="ai-chat-bubble ${msg.role === 'user' ? 'role-user' : 'role-assistant'}">
                         ${
                           msg.role !== 'user'
                             ? `<div class="ai-chat-meta-row">
                                  <span>🤖 ${escapeHtml(msg.engineLabel || activeBadge)}</span>
                                  <button type="button" class="btn btn-outline btn-compact" data-ai-copy-msg="${mIdx}" style="padding:2px 8px;min-height:28px;">📋 Copiar</button>
                                </div>`
                             : ''
                         }
                         <div>${escapeHtml(msg.text)}</div>
                       </div>`
                       )
                       .join('')}
                   </div>`
                : `<div class="card-subtle muted">Toca una consulta rápida arriba o escribe tu duda técnica abajo para obtener los pasos de medición.</div>`
            }
            ${ui.aiChatError ? `<div class="warning-box">⚠️ ${escapeHtml(ui.aiChatError)}</div>` : ''}
            <div style="display:flex;gap:8px;align-items:flex-end;">
              <div class="form-group" style="flex:1;">
                <label class="form-label" for="ai-chat-prompt">Consulta técnica</label>
                <textarea id="ai-chat-prompt" class="textarea" rows="2" placeholder="Ej. Tiene 3.9V en batería pero 0.08A fijo al dar power...">${escapeHtml(ui.aiChatPrompt)}</textarea>
              </div>
              <button type="button" class="btn btn-primary" id="ai-chat-send-btn" ${ui.aiChatBusy ? 'disabled' : ''}>
                ${ui.aiChatBusy ? '⏳' : 'Enviar'}
              </button>
            </div>
          </div>
        `
        }
      </div>
    `;
  }

  function bindAiAssistantEvents(container) {
    const openSettingsBtn = document.getElementById('ai-open-settings-btn');
    if (openSettingsBtn) {
      openSettingsBtn.addEventListener('click', () => {
        switchNav('settings');
        setTimeout(() => {
          const el = document.getElementById('settings-ai-engine-card');
          if (el && typeof el.scrollIntoView === 'function') {
            el.scrollIntoView({ behavior: 'smooth', block: 'center' });
          }
        }, 60);
      });
    }

    container.querySelectorAll('[data-ai-submode]').forEach((b) =>
      b.addEventListener('click', () => {
        ui.aiSubMode = b.getAttribute('data-ai-submode') || 'chat';
        renderGuides(container);
      })
    );

    if (ui.aiSubMode === 'whatsapp') {
      const bindField = (id, key) => {
        const el = document.getElementById(id);
        if (el) el.addEventListener('input', (e) => { ui[key] = e.target.value; });
      };
      bindField('ai-wa-client', 'aiWaClient');
      bindField('ai-wa-phone', 'aiWaPhone');
      bindField('ai-wa-device', 'aiWaDevice');
      bindField('ai-wa-repair', 'aiWaRepair');
      bindField('ai-wa-part', 'aiWaPart');
      bindField('ai-wa-price', 'aiWaPrice');
      bindField('ai-wa-delay', 'aiWaDelay');
      bindField('ai-wa-warranty', 'aiWaWarranty');
      bindField('ai-wa-draft-area', 'aiWaDraft');

      const getInputPayload = () => ({
        clientName: ui.aiWaClient,
        deviceModel: ui.aiWaDevice,
        repairSummary: ui.aiWaRepair,
        sparePartName: ui.aiWaPart,
        totalPriceLabel: ui.aiWaPrice,
        estimatedDelay: ui.aiWaDelay,
        warrantyDays: Number(ui.aiWaWarranty) || 30
      });

      const clearWaBtn = document.getElementById('ai-wa-clear-btn');
      if (clearWaBtn) {
        clearWaBtn.addEventListener('click', () => {
          ui.aiWaClient = '';
          ui.aiWaPhone = '';
          ui.aiWaDevice = '';
          ui.aiWaRepair = '';
          ui.aiWaPart = '';
          ui.aiWaPrice = '';
          ui.aiWaDraft = '';
          ui.aiWaError = '';
          renderGuides(container);
        });
      }

      const tplBtn = document.getElementById('ai-wa-template-btn');
      if (tplBtn) {
        tplBtn.addEventListener('click', () => {
          ui.aiWaDraft = buildFallbackWhatsAppQuote(getInputPayload());
          ui.aiWaEngineLabel = 'Plantilla Instantánea';
          ui.aiWaError = '';
          renderGuides(container);
        });
      }

      const genBtn = document.getElementById('ai-wa-generate-btn');
      if (genBtn) {
        genBtn.addEventListener('click', async () => {
          const payload = getInputPayload();
          ui.aiWaBusy = true;
          ui.aiWaError = '';
          renderGuides(container);
          try {
            const res = await runMultiEngineAiRequest({
              systemPrompt: WHATSAPP_QUOTE_SYSTEM_PROMPT,
              userPrompt: buildWhatsAppQuotePrompt(payload),
              fallbackBuilder: () => buildFallbackWhatsAppQuote(payload)
            });
            ui.aiWaDraft = res.text;
            ui.aiWaEngineLabel = res.engineLabel;
          } catch (err) {
            ui.aiWaDraft = buildFallbackWhatsAppQuote(payload);
            ui.aiWaEngineLabel = 'Plantilla de respaldo';
            ui.aiWaError = `${(err && err.message) || 'Error al consultar motor IA'} Se generó una plantilla lista para usar.`;
          } finally {
            ui.aiWaBusy = false;
            renderGuides(container);
          }
        });
      }

      const copyWaBtn = document.getElementById('ai-wa-copy-btn');
      if (copyWaBtn) {
        copyWaBtn.addEventListener('click', () => {
          copyTextToClipboard(ui.aiWaDraft || '', 'Presupuesto copiado al portapapeles ✓');
        });
      }

      const sendWaBtn = document.getElementById('ai-wa-send-btn');
      if (sendWaBtn) {
        sendWaBtn.addEventListener('click', () => {
          const msg = String(ui.aiWaDraft || '').trim();
          if (!msg) return;
          if (String(ui.aiWaPhone || '').trim()) {
            openWhatsApp(ui.aiWaPhone, msg);
          } else {
            window.open(`https://wa.me/?text=${encodeURIComponent(msg)}`, '_blank', 'noopener,noreferrer');
          }
        });
      }
      return;
    }

    const deviceEl = document.getElementById('ai-chat-device');
    if (deviceEl) deviceEl.addEventListener('input', (e) => { ui.aiChatDevice = e.target.value; });
    const issueEl = document.getElementById('ai-chat-issue');
    if (issueEl) issueEl.addEventListener('input', (e) => { ui.aiChatIssue = e.target.value; });
    const promptEl = document.getElementById('ai-chat-prompt');
    if (promptEl) promptEl.addEventListener('input', (e) => { ui.aiChatPrompt = e.target.value; });

    const quickPrompts = [
      'El equipo tiene consumo inicial o corto en la línea VBAT. ¿Cómo mido y ubico el componente en corto sin dañar la placa?',
      'Equipo mojado: enciende pero queda sin luz de fondo (backlight). ¿Qué líneas, diodo y bobina debo revisar?',
      'Conecto el cargador y marca 0.00A en el tester USB. ¿Paso a paso para medir VBUS, D+/D-, OVP y PMIC?',
      '¿Cómo forzar modo Download (Samsung), EDL 9008 (Qualcomm) o DFU (iPhone) paso a paso?'
    ];

    const submitDiagnosticQuestion = async (rawQuestion) => {
      const q = String(rawQuestion || '').trim();
      if (!q || ui.aiChatBusy) return;
      const userPrompt = buildDiagnosticChatPrompt(ui.aiChatDevice, ui.aiChatIssue, q);
      const historyBefore = ui.aiChatMessages.slice();
      ui.aiChatMessages.push({ role: 'user', text: q });
      ui.aiChatPrompt = '';
      ui.aiChatBusy = true;
      ui.aiChatError = '';
      renderGuides(container);

      try {
        const res = await runMultiEngineAiRequest({
          systemPrompt: WORKSHOP_AI_SYSTEM_PROMPT,
          userPrompt,
          history: historyBefore,
          fallbackBuilder: () => buildOfflineWorkshopDiagnosticReply(ui.aiChatDevice, ui.aiChatIssue, q)
        });
        ui.aiChatMessages.push({ role: 'assistant', text: res.text, engineLabel: res.engineLabel });
      } catch (err) {
        ui.aiChatError = (err && err.message) || 'No se pudo obtener respuesta del motor seleccionado.';
      } finally {
        ui.aiChatBusy = false;
        renderGuides(container);
      }
    };

    container.querySelectorAll('[data-ai-quick-idx]').forEach((b) =>
      b.addEventListener('click', () => {
        const idx = Number(b.getAttribute('data-ai-quick-idx'));
        if (quickPrompts[idx]) submitDiagnosticQuestion(quickPrompts[idx]);
      })
    );

    const sendChatBtn = document.getElementById('ai-chat-send-btn');
    if (sendChatBtn) {
      sendChatBtn.addEventListener('click', () => {
        const val = promptEl ? promptEl.value : ui.aiChatPrompt;
        submitDiagnosticQuestion(val);
      });
    }

    const clearChatBtn = document.getElementById('ai-chat-clear-btn');
    if (clearChatBtn) {
      clearChatBtn.addEventListener('click', () => {
        ui.aiChatMessages = [];
        ui.aiChatError = '';
        renderGuides(container);
      });
    }

    container.querySelectorAll('[data-ai-copy-msg]').forEach((b) =>
      b.addEventListener('click', () => {
        const idx = Number(b.getAttribute('data-ai-copy-msg'));
        const item = ui.aiChatMessages[idx];
        if (item && item.text) {
          copyTextToClipboard(item.text, 'Respuesta copiada ✓');
        }
      })
    );
  }

  // ==================== Screen: Settings & JSON Backup ====================
  function renderSettings(container) {
    const loggedIn = isAuthLoggedIn(authSession);
    const activeOrdersCount = countActiveOrders(state.orders);
    const vipSummary = getVipStatusSummary(vipLicense, activeOrdersCount, Date.now(), testerBetaMode);
    const adminOpen = Boolean(ui.adminUnlocked);

    container.innerHTML = `
      <div class="stack">
        <div class="card stack">
          <div class="card-header-row">
            <div>
              <h2 class="section-title">Mi Cuenta TallerFix (Respaldo en la Nube)</h2>
              <p class="muted" style="margin:2px 0 0;">
                Inicia sesión o crea tu cuenta para recuperar automáticamente órdenes, repuestos, caja y licencia VIP al reinstalar.
              </p>
            </div>
            <span class="badge ${loggedIn ? 'badge-listo' : 'badge-recibido'}">${loggedIn ? 'Conectada' : 'Invitado'}</span>
          </div>
          ${
            loggedIn
              ? `<div class="card-subtle card-header-row">
                   <div>
                     <div style="font-weight:800;">${escapeHtml(authSession.email)}</div>
                     <div class="muted mono" style="font-size:0.78rem;">UID: ${escapeHtml(authSession.userId)}</div>
                   </div>
                   <button type="button" class="btn btn-outline-primary btn-compact" id="settings-open-account-btn">Gestionar</button>
                 </div>`
              : `<button type="button" class="btn btn-primary btn-full" id="settings-open-account-btn">👤 Iniciar sesión / Crear cuenta</button>`
          }
        </div>

        <div class="${vipSummary.isVip ? 'vip-active-card' : 'card'} stack">
          <div class="card-header-row">
            <div>
              <h2 class="section-title">TallerFix PRO / VIP</h2>
              <div style="font-weight:800;color:${vipSummary.isVip ? '#065F46' : 'var(--ink)'};margin-top:2px;">${escapeHtml(vipSummary.headline)}</div>
              <div class="muted" style="color:${vipSummary.isVip ? '#047857' : 'var(--ink-muted)'};">${escapeHtml(vipSummary.detail)}</div>
            </div>
            <span class="badge ${vipSummary.isVip ? 'badge-listo' : 'badge-pro'}">${vipSummary.isVip ? 'VIP ACTIVO' : 'Plan Gratuito'}</span>
          </div>
          ${
            !isVipActive(vipLicense) && isVipTrialActive(vipTrial)
              ? `<div class="trial-active-banner" id="settings-trial-banner">
                   🎁 <span>${escapeHtml(getTrialBannerText(vipTrial))}</span>
                 </div>`
              : !isVipActive(vipLicense) && vipTrial && vipTrial.hasRecord
                ? `<div class="trial-expired-banner" id="settings-trial-expired-banner">
                     ⏳ <span>Tu prueba gratuita de 15 días venció. Activa una licencia para recuperar PRO.</span>
                   </div>`
                : ''
          }
          <button type="button" class="btn ${vipSummary.isVip ? 'btn-outline-primary' : 'btn-vip-gold'} btn-full" id="settings-open-vip-btn">
            ${vipSummary.isVip ? '👑 Ver detalles de mi Licencia VIP' : '👑 Obtener Licencia VIP / Activar Código'}
          </button>
        </div>

        <div class="card stack">
          <h2 class="section-title">Exportar / Importar Respaldo (.json)</h2>
          <p class="muted" style="margin:0;">
            Compatible con las copias de seguridad de TallerFix Android (órdenes, clientes, inventario, etiquetas y caja).
          </p>
          <div class="grid-2">
            <button type="button" class="btn btn-primary" id="export-json-btn">📤 Exportar respaldo (.json)</button>
            <label class="btn btn-outline-primary" style="cursor:pointer;">
              📥 Importar respaldo (.json)
              <input type="file" id="import-json-input" accept=".json,application/json" style="display:none;" />
            </label>
          </div>
          <div class="muted">
            Resumen actual: <strong>${state.orders.length}</strong> órdenes · <strong>${state.spareParts.length}</strong> repuestos · <strong>${state.cashMovements.length}</strong> movimientos de caja.
          </div>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <div>
              <h2 class="section-title">Novedades y ayuda</h2>
              <p class="muted" style="margin:2px 0 0;">
                Consulta las mejoras de la versión actual (v${escapeHtml(APP_VERSION)}) o repasa el tutorial inicial.
              </p>
            </div>
            <span class="badge badge-diagnostico">v${escapeHtml(APP_VERSION)}</span>
          </div>
          <div class="grid-2">
            <button type="button" class="btn btn-primary" id="open-whatsnew-btn">✨ Ver novedades de esta versión</button>
            <button type="button" class="btn btn-outline-primary" id="open-tutorial-btn">🎯 Iniciar Tour Guiado Completo</button>
          </div>
        </div>

        <div class="card stack" id="settings-ai-engine-card">
          ${(() => {
            const aiCfg = loadAiEngineSettings();
            const hasWebGpu = isWebGpuAvailable();
            return `
              <div class="card-header-row">
                <div>
                  <h2 class="section-title">Inteligencia Artificial Multi-Motor</h2>
                  <p class="muted" style="margin:2px 0 0;">
                    Sin límites ni bloqueos: elige IA Offline en navegador, Ollama local en tu PC o Gemini Nube.
                  </p>
                </div>
                <span class="badge badge-diagnostico">${escapeHtml(getAiEngineDisplayBadge(aiCfg))}</span>
              </div>

              <div class="ai-mode-grid">
                <button type="button" class="ai-mode-pill-btn ${aiCfg.mode === 'offline_web' ? 'active' : ''}" data-ai-mode="offline_web">
                  <span>📱</span>
                  <span>Offline App</span>
                </button>
                <button type="button" class="ai-mode-pill-btn ${aiCfg.mode === 'ollama' ? 'active' : ''}" data-ai-mode="ollama">
                  <span>🖥️</span>
                  <span>Ollama PC</span>
                </button>
                <button type="button" class="ai-mode-pill-btn ${aiCfg.mode === 'gemini' ? 'active' : ''}" data-ai-mode="gemini">
                  <span>☁️</span>
                  <span>Gemini Nube</span>
                </button>
              </div>

              ${
                aiCfg.mode === 'offline_web'
                  ? `<div class="card-subtle stack">
                       <div class="card-header-row">
                         <strong style="font-size:0.88rem;">IA Offline en el Navegador (WebLLM / Transformers.js)</strong>
                         <span class="badge ${hasWebGpu ? 'badge-listo' : 'badge-recibido'}">${hasWebGpu ? 'WebGPU OK' : 'Sin WebGPU (Respaldo)'}</span>
                       </div>
                       <div class="form-group">
                         <label class="form-label" for="settings-ai-offline-model">Modelo local en caché del navegador</label>
                         <select id="settings-ai-offline-model" class="select">
                           ${WEB_OFFLINE_MODELS.map(
                             (m) =>
                               `<option value="${escapeHtml(m.id)}" ${aiCfg.offlineModelId === m.id ? 'selected' : ''}>${escapeHtml(m.name)} (${escapeHtml(m.sizeLabel)})</option>`
                           ).join('')}
                         </select>
                       </div>
                       <button type="button" class="btn btn-primary btn-full" id="settings-ai-download-offline-btn" ${webOfflineRuntime.status === 'loading' ? 'disabled' : ''}>
                         ${webOfflineRuntime.status === 'loading' ? `⏳ Descargando (${webOfflineRuntime.progressPct}%)...` : '⬇️ Descargar / Cargar modelo en caché'}
                       </button>
                       ${
                         webOfflineRuntime.status === 'loading'
                           ? `<div class="ai-progress-track"><div class="ai-progress-fill" style="width:${webOfflineRuntime.progressPct}%;"></div></div>`
                           : ''
                       }
                       ${
                         webOfflineRuntime.progressText
                           ? `<div class="muted" style="font-size:0.78rem;">${escapeHtml(webOfflineRuntime.progressText)}</div>`
                           : `<div class="muted" style="font-size:0.78rem;">Si tu dispositivo no tiene WebGPU o aún no descargas pesos, el Asistente Técnico IA usa respaldo técnico automático sin internet.</div>`
                       }
                     </div>`
                  : aiCfg.mode === 'ollama'
                    ? `<div class="card-subtle stack">
                         <strong style="font-size:0.88rem;">Ollama Local (PC del Taller vía Wi-Fi)</strong>
                         <div class="form-group">
                           <label class="form-label" for="settings-ai-ollama-url">URL de Ollama en red local</label>
                           <input id="settings-ai-ollama-url" class="input mono" placeholder="http://192.168.1.100:11434" value="${escapeHtml(aiCfg.ollamaBaseUrl)}" />
                         </div>
                         <div class="grid-2">
                           <button type="button" class="btn btn-primary" id="settings-ai-test-ollama-btn" ${ui.ollamaTestStatus === 'testing' ? 'disabled' : ''}>
                             ${ui.ollamaTestStatus === 'testing' ? '⏳ Probando...' : '🔌 Probar Ollama'}
                           </button>
                           <button type="button" class="btn btn-outline-primary" id="settings-ai-save-ollama-btn">💾 Guardar URL/Modelo</button>
                         </div>
                         ${
                           ui.ollamaTestMessage
                             ? `<div class="${ui.ollamaTestStatus === 'error' ? 'warning-box' : 'trial-active-banner'}" style="font-size:0.8rem;">${escapeHtml(ui.ollamaTestMessage)}</div>`
                             : ''
                         }
                         ${
                           ui.ollamaModels.length
                             ? `<div class="stack" style="gap:6px;">
                                  <div class="form-label">Modelos detectados en tu PC (toca para elegir):</div>
                                  <div class="chip-row">
                                    ${ui.ollamaModels
                                      .map(
                                        (m) =>
                                          `<button type="button" class="filter-chip ${aiCfg.ollamaModelName === m.name ? 'active' : ''}" data-ollama-pick-model="${escapeHtml(m.name)}">${escapeHtml(m.name)}${m.sizeMb ? ` (${m.sizeMb} MB)` : ''}</button>`
                                      )
                                      .join('')}
                                  </div>
                                </div>`
                             : ''
                         }
                         <div class="form-group">
                           <label class="form-label" for="settings-ai-ollama-model">Nombre del modelo en Ollama</label>
                           <input id="settings-ai-ollama-model" class="input mono" placeholder="ej. llama3.2 o qwen2.5:3b" value="${escapeHtml(aiCfg.ollamaModelName)}" />
                         </div>
                         <div class="muted" style="font-size:0.75rem;">
                           En tu PC ejecuta Ollama con <span class="mono">OLLAMA_ORIGINS="*" OLLAMA_HOST=0.0.0.0 ollama serve</span> para permitir conexión desde el navegador del taller.
                         </div>
                       </div>`
                    : `<div class="card-subtle stack" id="settings-gemini-api-card">
                         <strong style="font-size:0.88rem;">API Key Gemini Nube (Asistente + Fotos IA)</strong>
                         <div class="form-group">
                           <label class="form-label" for="settings-gemini-api-key">API Key Gemini (Identificador por Foto y Asistente)</label>
                           <input
                             id="settings-gemini-api-key"
                             class="input mono"
                             type="password"
                             autocomplete="off"
                             placeholder="AIzaSy..."
                             value="${escapeHtml(loadGeminiPhotoApiKey())}"
                           />
                         </div>
                         <div class="grid-2">
                           <button type="button" class="btn btn-primary" id="settings-save-gemini-key-btn">💾 Guardar clave</button>
                           <a
                             href="${escapeHtml(GOOGLE_AI_STUDIO_APIKEY_URL)}"
                             target="_blank"
                             rel="noopener noreferrer"
                             class="btn btn-outline-primary"
                             id="settings-open-aistudio-btn"
                           >
                             🔗 Google AI Studio
                           </a>
                         </div>
                         <div class="muted" style="font-size:0.78rem;">
                           Obtén tu clave gratuita en Google AI Studio; se guarda localmente solo en este navegador.
                         </div>
                       </div>`
              }
            `;
          })()}
        </div>

        <div class="card stack" id="settings-feedback-card">
          <div class="card-header-row">
            <div>
              <h2 class="section-title">Reportar un problema o sugerencia</h2>
              <p class="muted" style="margin:2px 0 0;">
                Envía un aviso o idea de mejora directo al desarrollador para seguir mejorando TallerFix.
              </p>
            </div>
            <span class="badge badge-recibido">Soporte</span>
          </div>

          <form id="settings-report-form" class="stack">
            <div class="form-group">
              <label class="form-label" for="report-category-select">Categoría</label>
              <select id="report-category-select" class="input">
                ${REPORT_CATEGORIES.map(
                  (cat) => `<option value="${escapeHtml(cat)}" ${accountRuntime.reportCategory === cat ? 'selected' : ''}>${escapeHtml(cat)}</option>`
                ).join('')}
              </select>
            </div>
            <div class="form-group">
              <label class="form-label" for="report-message-input">Tu comentario o detalle del problema</label>
              <textarea
                id="report-message-input"
                class="input"
                rows="3"
                placeholder="Cuéntanos qué pasó, en qué pantalla estabas o qué te gustaría mejorar..."
              >${escapeHtml(accountRuntime.reportMessageText || '')}</textarea>
            </div>
            <button type="submit" class="btn btn-primary btn-full" id="settings-submit-report-btn" ${accountRuntime.reportBusy ? 'disabled' : ''}>
              ${accountRuntime.reportBusy ? '⏳ Enviando reporte...' : '📩 Enviar reporte'}
            </button>
          </form>

          ${
            accountRuntime.reportStatusMessage
              ? `<div id="settings-report-feedback" class="sync-feedback ${accountRuntime.reportStatusType === 'success' ? 'sync-feedback-ok' : accountRuntime.reportStatusType === 'error' ? 'sync-feedback-err' : ''}">
                   ${escapeHtml(accountRuntime.reportStatusMessage)}
                 </div>`
              : ''
          }

          ${
            accountRuntime.reportStatusType === 'success' || accountRuntime.reportStatusType === 'error'
              ? `<a
                   href="${escapeHtml(
                     buildUrgentReportWhatsAppUrl(
                       accountRuntime.lastSubmittedReportInfo || {
                         categoria: accountRuntime.reportCategory,
                         mensaje: accountRuntime.reportMessageText,
                         versionApp: APP_VERSION,
                         email: isAuthLoggedIn(authSession) ? authSession.email : 'Invitado'
                       },
                       cloudConfig.vipPurchaseUrl
                     )
                   )}"
                   target="_blank"
                   rel="noopener noreferrer"
                   class="btn btn-whatsapp btn-full"
                   id="settings-urgent-whatsapp-btn"
                 >
                   📲 Avisar urgente por WhatsApp
                 </a>`
              : ''
          }
        </div>

        ${
          adminOpen
            ? `
          <div class="card stack" id="admin-config-panel" style="border:1.5px solid var(--primary);">
            <div class="card-header-row">
              <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                <h2 class="section-title">Configuración Técnica (Administrador)</h2>
                <span class="badge badge-listo">Desbloqueado</span>
              </div>
              <button type="button" class="btn btn-outline btn-compact" id="admin-lock-btn">🔒 Ocultar</button>
            </div>

            <div class="muted" style="margin:0;">
              Configura la conexión a Supabase REST, el enlace VIP y las opciones de prueba.
            </div>

            <div class="form-group">
              <label class="form-label" for="cloud-supabase-url">Supabase URL</label>
              <input id="cloud-supabase-url" class="input" type="url" placeholder="https://cbhvchqjtqrlmvbcfbmh.supabase.co" value="${escapeHtml(cloudConfig.supabaseUrl)}" />
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="cloud-supabase-key">Supabase Anon Key</label>
                <input id="cloud-supabase-key" class="input mono" placeholder="sb_publishable_..." value="${escapeHtml(cloudConfig.supabaseAnonKey)}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="cloud-taller-id">ID de Taller</label>
                <input id="cloud-taller-id" class="input" placeholder="mi_taller" value="${escapeHtml(cloudConfig.tallerId)}" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="cloud-vip-purchase-url">Enlace de pago o WhatsApp VIP (opcional)</label>
              <input id="cloud-vip-purchase-url" class="input" placeholder="Por defecto: +5491154703299 o link de pago" value="${escapeHtml(cloudConfig.vipPurchaseUrl || '')}" />
            </div>

            <label class="admin-toggle-row" for="admin-tester-beta-toggle">
              <div>
                <div style="font-weight:800;font-size:0.9rem;">Modo Tester Beta</div>
                <div class="muted" style="font-size:0.78rem;">Activa funciones PRO / VIP localmente para pruebas</div>
              </div>
              <input type="checkbox" id="admin-tester-beta-toggle" ${testerBetaMode ? 'checked' : ''} />
            </label>

            <div class="muted mono" style="font-size:0.74rem;">Device ID: ${escapeHtml(deviceId)}</div>

            <button type="button" class="btn btn-primary btn-full" id="cloud-sync-now-btn" ${cloudSyncRuntime.isSyncing ? 'disabled' : ''}>
              ${
                cloudSyncRuntime.isSyncing
                  ? '⏳ Sincronizando...'
                  : '☁️ Probar conexión y Sincronizar ahora'
              }
            </button>

            ${
              cloudSyncRuntime.statusMessage
                ? `<div id="cloud-sync-feedback" class="sync-feedback ${cloudSyncRuntime.statusType === 'success' ? 'sync-feedback-ok' : cloudSyncRuntime.statusType === 'error' ? 'sync-feedback-err' : ''}">
                     ${escapeHtml(cloudSyncRuntime.statusMessage)}${cloudSyncRuntime.statusType === 'success' && cloudConfig.lastSyncMillis ? ` (${formatDateTime(cloudConfig.lastSyncMillis)})` : ''}
                   </div>`
                : cloudConfig.lastSyncMillis
                  ? `<div class="muted">Última sincronización: ${formatDateTime(cloudConfig.lastSyncMillis)}</div>`
                  : ''
            }

            <div class="admin-license-gen-box stack" id="admin-license-gen-box">
              <div class="card-header-row">
                <div>
                  <div style="font-weight:800;font-size:0.95rem;">🔑 Generador Rápido de Licencias</div>
                  <div class="muted" style="font-size:0.78rem;">Crea un código único y lo registra automáticamente en Supabase.</div>
                </div>
                <span class="badge badge-pro">VIP GEN</span>
              </div>

              <div class="grid-2">
                <button
                  type="button"
                  class="btn btn-primary"
                  id="admin-gen-monthly-btn"
                  ${accountRuntime.genBusy ? 'disabled' : ''}
                >
                  ${accountRuntime.genBusy ? '⏳ Creando...' : '📅 Crear Código Mensual (30 días)'}
                </button>
                <button
                  type="button"
                  class="btn btn-vip-gold"
                  id="admin-gen-lifetime-btn"
                  ${accountRuntime.genBusy ? 'disabled' : ''}
                >
                  ${accountRuntime.genBusy ? '⏳ Creando...' : '👑 Crear Código De Por Vida (Vitalicio)'}
                </button>
              </div>

              ${
                accountRuntime.generatedCode
                  ? `<div class="generated-license-card stack" id="admin-generated-license-result">
                       <div class="card-header-row">
                         <div>
                           <div class="muted" style="font-size:0.76rem;">Código generado y activo en Supabase</div>
                           <div class="mono generated-license-code" id="admin-generated-code-text">${escapeHtml(accountRuntime.generatedCode)}</div>
                         </div>
                         <span class="badge badge-listo">${accountRuntime.generatedPlanType === 'VITALICIA' ? 'VITALICIA' : 'MENSUAL'}</span>
                       </div>
                       <div class="muted" style="font-size:0.78rem;">
                         ${
                           accountRuntime.generatedPlanType === 'VITALICIA'
                             ? 'Sin fecha de vencimiento (De por vida).'
                             : `Válida por 30 días (vence: ${formatDate(parseLicenseExpiryMillis(accountRuntime.generatedExpiresIso))}).`
                         }
                       </div>
                       <button type="button" class="btn btn-whatsapp btn-full" id="admin-copy-whatsapp-license-btn">
                         📋📲 Copiar y enviar por WhatsApp
                       </button>
                     </div>`
                  : ''
              }

              ${
                accountRuntime.genMessage
                  ? `<div class="sync-feedback ${accountRuntime.genType === 'success' ? 'sync-feedback-ok' : accountRuntime.genType === 'error' ? 'sync-feedback-err' : ''}">${escapeHtml(accountRuntime.genMessage)}</div>`
                  : ''
              }
            </div>

            <div class="admin-reports-box stack" id="admin-reports-box">
              <div class="card-header-row">
                <div>
                  <div style="font-weight:800;font-size:0.95rem;">📬 Reportes de usuarios</div>
                  <div class="muted" style="font-size:0.78rem;">Consulta fallas y sugerencias enviadas desde la app.</div>
                </div>
              </div>
              <button type="button" class="btn btn-outline-primary btn-full" id="admin-view-reports-btn" ${accountRuntime.adminReportsBusy ? 'disabled' : ''}>
                ${accountRuntime.adminReportsBusy ? '⏳ Cargando reportes...' : '📋 Ver reportes de usuarios'}
              </button>
            </div>

            <div class="grid-2" style="padding-top:4px;">
              <button type="button" class="btn btn-outline" id="load-demo-btn">🧪 Cargar ejemplo rápido</button>
              <button type="button" class="btn btn-outline-danger" id="clear-all-btn">🗑️ Borrar datos locales</button>
            </div>
          </div>
        `
            : ''
        }

        <div class="admin-footer-wrap">
          <button type="button" class="btn-admin-discrete" id="settings-admin-access-btn">
            ${adminOpen ? '🔓 Panel Administrador activo' : '🔒 Acceso Administrador'}
          </button>
        </div>
      </div>
    `;

    const openAccBtn = document.getElementById('settings-open-account-btn');
    if (openAccBtn) openAccBtn.addEventListener('click', () => openAccountVipModal('account'));
    const openVipBtn = document.getElementById('settings-open-vip-btn');
    if (openVipBtn) openVipBtn.addEventListener('click', () => openAccountVipModal('vip'));

    const adminAccessBtn = document.getElementById('settings-admin-access-btn');
    if (adminAccessBtn) {
      adminAccessBtn.addEventListener('click', () => {
        if (ui.adminUnlocked) {
          ui.adminUnlocked = false;
          render();
          return;
        }
        openModal(
          'Acceso Administrador',
          `<form id="admin-pin-form" class="stack">
             <p class="muted" style="margin:0;">Ingresa el PIN maestro para ver la configuración técnica y el Modo Tester Beta.</p>
             <div class="form-group">
               <label class="form-label" for="admin-pin-input">PIN maestro</label>
               <input id="admin-pin-input" class="input mono" type="password" inputmode="numeric" autocomplete="off" placeholder="••••••" required />
             </div>
             <div id="admin-pin-error" class="sync-feedback sync-feedback-err hidden"></div>
             <div class="grid-2">
               <button type="button" class="btn btn-outline" id="admin-pin-cancel">Cancelar</button>
               <button type="submit" class="btn btn-primary" id="admin-pin-submit">Desbloquear</button>
             </div>
           </form>`,
          () => {
            const pinInput = document.getElementById('admin-pin-input');
            const errBox = document.getElementById('admin-pin-error');
            const cancelBtn = document.getElementById('admin-pin-cancel');
            if (pinInput) setTimeout(() => pinInput.focus(), 40);
            if (cancelBtn) cancelBtn.addEventListener('click', closeModal);
            const pinForm = document.getElementById('admin-pin-form');
            if (pinForm) {
              pinForm.addEventListener('submit', (e) => {
                e.preventDefault();
                if (verifyAdminPin(pinInput ? pinInput.value : '')) {
                  ui.adminUnlocked = true;
                  closeModal();
                  showToast('Panel Administrador desbloqueado.', 'success');
                  render();
                } else if (errBox) {
                  errBox.textContent = 'PIN incorrecto.';
                  errBox.classList.remove('hidden');
                }
              });
            }
          }
        );
      });
    }

    if (adminOpen) {
      const lockBtn = document.getElementById('admin-lock-btn');
      if (lockBtn) {
        lockBtn.addEventListener('click', () => {
          ui.adminUnlocked = false;
          render();
        });
      }

      const cloudUrlInput = document.getElementById('cloud-supabase-url');
      const cloudKeyInput = document.getElementById('cloud-supabase-key');
      const cloudTallerInput = document.getElementById('cloud-taller-id');
      const cloudVipUrlInput = document.getElementById('cloud-vip-purchase-url');
      const persistCloudInputs = () => {
        saveCloudConfig({
          ...cloudConfig,
          supabaseUrl: cloudUrlInput ? cloudUrlInput.value : cloudConfig.supabaseUrl,
          supabaseAnonKey: cloudKeyInput ? cloudKeyInput.value : cloudConfig.supabaseAnonKey,
          tallerId: cloudTallerInput ? cloudTallerInput.value : cloudConfig.tallerId,
          vipPurchaseUrl: cloudVipUrlInput ? cloudVipUrlInput.value : cloudConfig.vipPurchaseUrl
        });
      };
      if (cloudUrlInput) cloudUrlInput.addEventListener('input', persistCloudInputs);
      if (cloudKeyInput) cloudKeyInput.addEventListener('input', persistCloudInputs);
      if (cloudTallerInput) cloudTallerInput.addEventListener('input', persistCloudInputs);
      if (cloudVipUrlInput) cloudVipUrlInput.addEventListener('input', persistCloudInputs);

      const testerToggle = document.getElementById('admin-tester-beta-toggle');
      if (testerToggle) {
        testerToggle.addEventListener('change', (e) => {
          saveTesterBetaMode(Boolean(e.target.checked));
          showToast(
            testerBetaMode ? 'Modo Tester Beta activado.' : 'Modo Tester Beta desactivado.',
            'success'
          );
          render();
        });
      }

      const syncNowBtn = document.getElementById('cloud-sync-now-btn');
      if (syncNowBtn) {
        syncNowBtn.addEventListener('click', () => {
          persistCloudInputs();
          syncWithSupabase({ manual: true, requireVip: true });
        });
      }

      async function createAndRegisterVipLicense(planType) {
        persistCloudInputs();
        const validationErr = validateCloudConfig(cloudConfig);
        if (validationErr) {
          accountRuntime.genBusy = false;
          accountRuntime.genType = 'error';
          accountRuntime.genMessage = validationErr;
          renderSettings(container);
          return;
        }
        accountRuntime.genBusy = true;
        accountRuntime.genType = 'idle';
        accountRuntime.genMessage = 'Generando y registrando licencia en Supabase...';
        renderSettings(container);

        try {
          let createdPayload = null;
          let lastError = null;
          for (let attempt = 0; attempt < 2; attempt += 1) {
            const payload = buildSupabaseLicenseCreatePayload(planType, Date.now());
            const req = buildSupabaseLicenseCreateRequest(cloudConfig, payload);
            const res = await fetch(req.url, req.options);
            const text = await res.text();
            if (res.ok) {
              createdPayload = payload;
              break;
            }
            let errMsg = `HTTP ${res.status}`;
            try {
              const parsed = JSON.parse(text);
              errMsg = parsed.message || parsed.msg || parsed.hint || parsed.error_description || errMsg;
            } catch (_e) {
              if (text) errMsg = `${errMsg}: ${text.slice(0, 120)}`;
            }
            lastError = `Error al crear licencia (${errMsg})`;
            if (res.status !== 409) break;
          }

          accountRuntime.genBusy = false;
          if (createdPayload) {
            accountRuntime.generatedCode = createdPayload.codigo;
            accountRuntime.generatedPlanType = createdPayload.tipo;
            accountRuntime.generatedExpiresIso = createdPayload.fecha_vencimiento;
            accountRuntime.genType = 'success';
            accountRuntime.genMessage = `Código ${createdPayload.codigo} guardado en Supabase ✓`;
            showToast(`Licencia ${createdPayload.codigo} creada ✓`, 'success');
          } else {
            accountRuntime.genType = 'error';
            accountRuntime.genMessage = lastError || 'No se pudo registrar la licencia en Supabase.';
            showToast(accountRuntime.genMessage, 'error');
          }
        } catch (err) {
          accountRuntime.genBusy = false;
          accountRuntime.genType = 'error';
          accountRuntime.genMessage = `Sin conexión al crear licencia: ${(err && err.message) || 'error de red'}`;
          showToast(accountRuntime.genMessage, 'error');
        }
        renderSettings(container);
      }

      const genMonthlyBtn = document.getElementById('admin-gen-monthly-btn');
      if (genMonthlyBtn) {
        genMonthlyBtn.addEventListener('click', () => createAndRegisterVipLicense('MENSUAL'));
      }
      const genLifetimeBtn = document.getElementById('admin-gen-lifetime-btn');
      if (genLifetimeBtn) {
        genLifetimeBtn.addEventListener('click', () => createAndRegisterVipLicense('VITALICIA'));
      }

      const copyShareLicenseBtn = document.getElementById('admin-copy-whatsapp-license-btn');
      if (copyShareLicenseBtn) {
        copyShareLicenseBtn.addEventListener('click', async () => {
          const code = accountRuntime.generatedCode;
          if (!code) return;
          try {
            if (navigator.clipboard && navigator.clipboard.writeText) {
              await navigator.clipboard.writeText(code);
            } else {
              const temp = document.createElement('textarea');
              temp.value = code;
              temp.setAttribute('readonly', '');
              temp.style.position = 'fixed';
              temp.style.opacity = '0';
              document.body.appendChild(temp);
              temp.select();
              document.execCommand('copy');
              temp.remove();
            }
            showToast(`Código ${code} copiado. Abriendo WhatsApp...`, 'success');
          } catch (_e) {
            showToast('Abriendo WhatsApp con el código...', 'info');
          }
          const waUrl = buildShareVipCodeWhatsAppUrl(
            code,
            accountRuntime.generatedPlanType,
            accountRuntime.generatedExpiresIso
          );
          window.open(waUrl, '_blank', 'noopener');
        });
      }

      const viewReportsBtn = document.getElementById('admin-view-reports-btn');
      if (viewReportsBtn) {
        viewReportsBtn.addEventListener('click', () => {
          persistCloudInputs();
          openAdminReportsModal();
        });
      }
    }

    container.querySelectorAll('[data-ai-mode]').forEach((btn) =>
      btn.addEventListener('click', () => {
        const mode = btn.getAttribute('data-ai-mode') || 'offline_web';
        saveAiEngineSettings({ mode });
        renderSettings(container);
      })
    );

    const offlineModelSelect = document.getElementById('settings-ai-offline-model');
    if (offlineModelSelect) {
      offlineModelSelect.addEventListener('change', (e) => {
        saveAiEngineSettings({ offlineModelId: e.target.value });
        renderSettings(container);
      });
    }

    const downloadOfflineBtn = document.getElementById('settings-ai-download-offline-btn');
    if (downloadOfflineBtn) {
      downloadOfflineBtn.addEventListener('click', async () => {
        const cfg = loadAiEngineSettings();
        await preloadWebOfflineModel(cfg.offlineModelId, () => {
          if (ui.activeTab === 'settings') renderSettings(container);
        });
      });
    }

    const saveOllamaBtn = document.getElementById('settings-ai-save-ollama-btn');
    if (saveOllamaBtn) {
      saveOllamaBtn.addEventListener('click', () => {
        const urlInput = document.getElementById('settings-ai-ollama-url');
        const modelInput = document.getElementById('settings-ai-ollama-model');
        saveAiEngineSettings({
          mode: 'ollama',
          ollamaBaseUrl: urlInput ? urlInput.value : DEFAULT_OLLAMA_BASE_URL,
          ollamaModelName: modelInput ? modelInput.value : ''
        });
        showToast('Configuración de Ollama guardada ✓', 'success');
        renderSettings(container);
      });
    }

    const testOllamaBtn = document.getElementById('settings-ai-test-ollama-btn');
    if (testOllamaBtn) {
      testOllamaBtn.addEventListener('click', async () => {
        const urlInput = document.getElementById('settings-ai-ollama-url');
        const baseUrl = normalizeOllamaBaseUrl(urlInput ? urlInput.value : DEFAULT_OLLAMA_BASE_URL);
        saveAiEngineSettings({ mode: 'ollama', ollamaBaseUrl: baseUrl });
        ui.ollamaTestStatus = 'testing';
        ui.ollamaTestMessage = 'Conectando con Ollama...';
        renderSettings(container);
        try {
          const models = await fetchOllamaTags(fetch, baseUrl);
          ui.ollamaModels = models;
          if (models.length) {
            const curCfg = loadAiEngineSettings();
            if (!curCfg.ollamaModelName) {
              saveAiEngineSettings({ ollamaModelName: models[0].name });
            }
            ui.ollamaTestStatus = 'ok';
            ui.ollamaTestMessage = `Conexión OK ✓ · ${models.length} modelo(s) detectado(s).`;
          } else {
            ui.ollamaTestStatus = 'ok';
            ui.ollamaTestMessage = 'Ollama respondió OK, pero no tiene modelos descargados aún (ejecuta "ollama pull qwen2.5:3b").';
          }
        } catch (err) {
          ui.ollamaModels = [];
          ui.ollamaTestStatus = 'error';
          ui.ollamaTestMessage = `No se pudo conectar (${(err && err.message) || 'red/CORS'}). Verifica Wi-Fi y OLLAMA_ORIGINS="*".`;
        }
        renderSettings(container);
      });
    }

    container.querySelectorAll('[data-ollama-pick-model]').forEach((chip) =>
      chip.addEventListener('click', () => {
        const modelName = chip.getAttribute('data-ollama-pick-model') || '';
        saveAiEngineSettings({ mode: 'ollama', ollamaModelName: modelName });
        showToast(`Modelo Ollama seleccionado: ${modelName}`, 'success');
        renderSettings(container);
      })
    );

    const saveGeminiKeyBtn = document.getElementById('settings-save-gemini-key-btn');
    if (saveGeminiKeyBtn) {
      saveGeminiKeyBtn.addEventListener('click', () => {
        const inputEl = document.getElementById('settings-gemini-api-key');
        const saved = saveGeminiPhotoApiKey(inputEl ? inputEl.value : '');
        saveAiEngineSettings({ geminiApiKey: saved });
        showToast(
          saved
            ? 'API Key de Gemini guardada en este navegador ✓'
            : 'API Key de Gemini eliminada.',
          'success'
        );
      });
    }

    const reportCatSelect = document.getElementById('report-category-select');
    if (reportCatSelect) {
      reportCatSelect.addEventListener('change', (e) => {
        accountRuntime.reportCategory = e.target.value;
      });
    }
    const reportMsgInput = document.getElementById('report-message-input');
    if (reportMsgInput) {
      reportMsgInput.addEventListener('input', (e) => {
        accountRuntime.reportMessageText = e.target.value;
      });
    }
    const reportForm = document.getElementById('settings-report-form');
    if (reportForm) {
      reportForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const rawText = reportMsgInput ? reportMsgInput.value : accountRuntime.reportMessageText;
        const cleanText = String(rawText || '').trim();
        if (!cleanText) {
          accountRuntime.reportStatusType = 'error';
          accountRuntime.reportStatusMessage = 'Escribe un comentario o detalle antes de enviar el reporte.';
          renderSettings(container);
          return;
        }
        const category = reportCatSelect ? reportCatSelect.value : accountRuntime.reportCategory;
        accountRuntime.reportCategory = category;
        accountRuntime.reportMessageText = rawText;

        const deviceLabel = `Web/PWA (${typeof navigator !== 'undefined' && navigator.platform ? navigator.platform : 'Navegador'})`;
        const reportInfo = {
          userId: isAuthLoggedIn(authSession) ? authSession.userId : '',
          email: isAuthLoggedIn(authSession) ? authSession.email : 'Invitado',
          versionApp: APP_VERSION,
          dispositivo: deviceLabel,
          categoria: category,
          mensaje: cleanText
        };
        accountRuntime.lastSubmittedReportInfo = reportInfo;

        const validationErr = validateCloudConfig(cloudConfig);
        if (validationErr) {
          accountRuntime.reportBusy = false;
          accountRuntime.reportStatusType = 'error';
          accountRuntime.reportStatusMessage = `${validationErr} También puedes avisar por WhatsApp abajo.`;
          renderSettings(container);
          return;
        }

        accountRuntime.reportBusy = true;
        accountRuntime.reportStatusType = 'idle';
        accountRuntime.reportStatusMessage = '';
        renderSettings(container);

        try {
          const payload = buildProblemReportPayload(reportInfo);
          const req = buildSupabaseReportInsertRequest(cloudConfig, payload);
          const res = await fetch(req.url, req.options);
          const text = await res.text();
          accountRuntime.reportBusy = false;
          if (res.ok) {
            accountRuntime.reportMessageText = '';
            accountRuntime.reportStatusType = 'success';
            accountRuntime.reportStatusMessage = '¡Gracias! Tu reporte fue enviado al desarrollador ✓';
            showToast('¡Gracias! Tu reporte fue enviado al desarrollador ✓', 'success');
          } else {
            let errMsg = `HTTP ${res.status}`;
            try {
              const parsed = JSON.parse(text);
              errMsg = parsed.message || parsed.msg || parsed.hint || errMsg;
            } catch (_parseErr) {
              if (text) errMsg = `${errMsg}: ${text.slice(0, 100)}`;
            }
            accountRuntime.reportStatusType = 'error';
            accountRuntime.reportStatusMessage = `No se pudo enviar (${errMsg}). Puedes avisar por WhatsApp.`;
          }
        } catch (err) {
          accountRuntime.reportBusy = false;
          accountRuntime.reportStatusType = 'error';
          accountRuntime.reportStatusMessage = `Sin conexión (${(err && err.message) || 'error de red'}). Usa el botón de WhatsApp si es urgente.`;
        }
        renderSettings(container);
      });
    }

    document.getElementById('export-json-btn').addEventListener('click', () => {
      const payload = buildBackupPayload(state);
      const jsonStr = JSON.stringify(payload, null, 2);
      const d = new Date();
      const stamp = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}_${String(d.getHours()).padStart(2, '0')}-${String(d.getMinutes()).padStart(2, '0')}`;
      const filename = `TallerFix_Backup_${stamp}.json`;
      const blob = new Blob([jsonStr], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      showToast(`Respaldo exportado (${payload.totalOrders} órdenes).`, 'success');
    });

    document.getElementById('import-json-input').addEventListener('change', (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const imported = parseBackupPayload(String(reader.result || ''));
          openModal(
            'Confirmar importación de respaldo',
            `<p>Se encontraron <strong>${imported.orders.length}</strong> órdenes, <strong>${imported.spareParts.length}</strong> repuestos y <strong>${imported.cashMovements.length}</strong> movimientos de caja.</p>
             <div class="stack" style="margin-top:12px;">
               <button type="button" class="btn btn-primary" id="imp-merge-btn">Combinar con datos actuales (recomendado)</button>
               <button type="button" class="btn btn-danger" id="imp-replace-btn">Reemplazar todo</button>
               <button type="button" class="btn btn-outline" id="imp-cancel-btn">Cancelar</button>
             </div>`,
            () => {
              document.getElementById('imp-cancel-btn').addEventListener('click', closeModal);
              document.getElementById('imp-replace-btn').addEventListener('click', () => {
                state.orders = imported.orders;
                state.spareParts = imported.spareParts;
                if (imported.workshopTags.length) state.workshopTags = imported.workshopTags;
                state.cashMovements = imported.cashMovements;
                saveState();
                closeModal();
                showToast('Respaldo restaurado.', 'success');
                render();
                if (hasProAccess(vipLicense) && !validateCloudConfig(cloudConfig)) syncWithSupabase({ manual: false });
              });
              document.getElementById('imp-merge-btn').addEventListener('click', () => {
                const existingCodes = new Set(state.orders.map((o) => o.orderCode));
                imported.orders.forEach((o) => {
                  if (!existingCodes.has(o.orderCode)) state.orders.push(o);
                });
                const existingParts = new Set(state.spareParts.map((p) => p.name.toLowerCase()));
                imported.spareParts.forEach((p) => {
                  if (!existingParts.has(p.name.toLowerCase())) state.spareParts.push(p);
                });
                const existingTags = new Set(state.workshopTags.map((t) => t.name.toLowerCase()));
                imported.workshopTags.forEach((t) => {
                  if (!existingTags.has(t.name.toLowerCase())) state.workshopTags.push(t);
                });
                state.cashMovements.push(...imported.cashMovements);
                saveState();
                closeModal();
                showToast('Respaldo combinado correctamente.', 'success');
                render();
                if (hasProAccess(vipLicense) && !validateCloudConfig(cloudConfig)) syncWithSupabase({ manual: false });
              });
            }
          );
        } catch (err) {
          showToast(err.message || 'Archivo JSON inválido.', 'error');
        }
      };
      reader.readAsText(file);
      e.target.value = '';
    });

    const openWhatsNewBtn = document.getElementById('open-whatsnew-btn');
    if (openWhatsNewBtn) {
      openWhatsNewBtn.addEventListener('click', () => {
        openWhatsNewModal();
      });
    }

    document.getElementById('open-tutorial-btn').addEventListener('click', () => {
      startSpotlightTour('full', 0);
    });
  }

  // ==================== Signature Pad Modal, Budget Calculator & Public Tracking Screen ====================
  function openSignaturePadModal(onSave) {
    openModal(
      'Firma Digital del Cliente',
      `<div class="stack">
         <div class="muted" style="font-size:0.84rem;">Pide al cliente que firme con el dedo o mouse dentro del recuadro blanco.</div>
         <div class="signature-canvas-wrap">
           <canvas id="signature-pad-canvas" class="signature-canvas" width="600" height="240"></canvas>
         </div>
         <div class="grid-2">
           <button type="button" class="btn btn-outline" id="sig-clear-btn">🧹 Limpiar</button>
           <button type="button" class="btn btn-primary" id="sig-save-btn">💾 Guardar firma</button>
         </div>
       </div>`,
      () => {
        const canvas = document.getElementById('signature-pad-canvas');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        let drawing = false;
        let hasInk = false;

        function resetCanvas() {
          ctx.fillStyle = '#FFFFFF';
          ctx.fillRect(0, 0, canvas.width, canvas.height);
          ctx.strokeStyle = '#0F172A';
          ctx.lineWidth = 3.5;
          ctx.lineCap = 'round';
          ctx.lineJoin = 'round';
          hasInk = false;
        }
        resetCanvas();

        function getPoint(e) {
          const rect = canvas.getBoundingClientRect();
          const scaleX = canvas.width / Math.max(1, rect.width);
          const scaleY = canvas.height / Math.max(1, rect.height);
          return {
            x: (e.clientX - rect.left) * scaleX,
            y: (e.clientY - rect.top) * scaleY
          };
        }

        canvas.addEventListener('pointerdown', (e) => {
          e.preventDefault();
          drawing = true;
          canvas.setPointerCapture(e.pointerId);
          const pt = getPoint(e);
          ctx.beginPath();
          ctx.moveTo(pt.x, pt.y);
          ctx.lineTo(pt.x + 0.1, pt.y + 0.1);
          ctx.stroke();
          hasInk = true;
        });

        canvas.addEventListener('pointermove', (e) => {
          if (!drawing) return;
          e.preventDefault();
          const pt = getPoint(e);
          ctx.lineTo(pt.x, pt.y);
          ctx.stroke();
          hasInk = true;
        });

        const stopDraw = () => {
          drawing = false;
        };
        canvas.addEventListener('pointerup', stopDraw);
        canvas.addEventListener('pointercancel', stopDraw);

        document.getElementById('sig-clear-btn').addEventListener('click', resetCanvas);
        document.getElementById('sig-save-btn').addEventListener('click', () => {
          if (!hasInk) {
            showToast('Dibuja la firma del cliente antes de guardar.', 'error');
            return;
          }
          const dataUrl = canvas.toDataURL('image/png');
          const cleanBase64 = stripSignatureDataUrlPrefix(dataUrl);
          closeModal();
          if (typeof onSave === 'function') onSave(cleanBase64);
        });
      }
    );
  }

  function openBudgetCalculatorModal() {
    const cur = state.settings.currency || '$';
    let rates = loadCustomFeeRates();
    let selectedId = DEFAULT_PAYMENT_CALCULATOR_PRESETS[2].id; // Mercado Pago / Crédito 1 cuota default or user switches
    let partCostStr = '';
    let laborCostStr = '';
    let titleStr = '';
    let phoneStr = '';

    function currentPreset() {
      return DEFAULT_PAYMENT_CALCULATOR_PRESETS.find((p) => p.id === selectedId) || DEFAULT_PAYMENT_CALCULATOR_PRESETS[0];
    }

    function computeCurrentResult() {
      const preset = currentPreset();
      return calculateBudgetWithFees({
        partCost: parseFloat(partCostStr) || 0,
        laborCost: parseFloat(laborCostStr) || 0,
        feePercent: rates[preset.id] != null ? rates[preset.id] : preset.defaultFeePercent,
        installments: preset.installments
      });
    }

    function renderResultHtml() {
      const preset = currentPreset();
      const res = computeCurrentResult();
      return `
        <div class="calc-result-card">
          <div class="card-header-row">
            <span class="meta-item-label" style="color:#065F46;">TOTAL FINAL A COBRAR</span>
            <span class="badge badge-listo">${escapeHtml(preset.label)} (${res.feePercent}%)</span>
          </div>
          <div class="calc-total-big">${formatCurrency(res.totalToCharge, cur)}</div>
          <div style="font-size:0.92rem;font-weight:800;color:#064E3B;">
            ${
              res.installments > 1
                ? `${res.installments} cuotas de ${formatCurrency(res.installmentAmount, cur)}`
                : 'Pago en 1 sola cuota / contado'
            }
          </div>
          <div style="display:flex;justify-content:space-between;flex-wrap:wrap;gap:8px;font-size:0.82rem;border-top:1px solid rgba(6,95,70,0.2);padding-top:8px;">
            <span>Comisión estimada: <strong class="mono">${formatCurrency(res.estimatedCommissionFee, cur)}</strong></span>
            <span>Ganancia neta taller: <strong class="mono">${formatCurrency(res.cleanNetProfit, cur)}</strong></span>
          </div>
        </div>
      `;
    }

    openModal(
      'Calculadora de Presupuestos y Cuotas',
      `<div class="stack">
         <div class="grid-2">
           <div class="form-group">
             <label class="form-label" for="calc-part-input">Costo del repuesto (${cur})</label>
             <input id="calc-part-input" class="input mono" type="number" step="0.01" min="0" placeholder="0.00" />
           </div>
           <div class="form-group">
             <label class="form-label" for="calc-labor-input">Mano de obra deseada (${cur})</label>
             <input id="calc-labor-input" class="input mono" type="number" step="0.01" min="0" placeholder="0.00" />
           </div>
         </div>

         <div class="form-group">
           <label class="form-label">Medio de pago / Cuotas</label>
           <div class="chip-row" id="calc-preset-chips">
             ${DEFAULT_PAYMENT_CALCULATOR_PRESETS.map(
               (p) =>
                 `<button type="button" class="filter-chip ${p.id === selectedId ? 'active' : ''}" data-calc-preset="${p.id}">${escapeHtml(p.label)} (${rates[p.id]}%)</button>`
             ).join('')}
           </div>
         </div>

         <div style="display:flex;gap:8px;align-items:flex-end;">
           <div class="form-group" style="flex:1;">
             <label class="form-label" for="calc-fee-input">Comisión editable para este medio (%)</label>
             <input id="calc-fee-input" class="input mono" type="number" step="0.1" min="0" max="95" value="${rates[selectedId]}" />
           </div>
           <button type="button" class="btn btn-outline btn-compact" id="calc-reset-fees-btn">Restaurar %</button>
         </div>

         <div id="calc-live-result">${renderResultHtml()}</div>

         <div class="grid-2">
           <div class="form-group">
             <label class="form-label" for="calc-title-input">Equipo / Falla (opcional)</label>
             <input id="calc-title-input" class="input" placeholder="Ej. Módulo Samsung A54" />
           </div>
           <div class="form-group">
             <label class="form-label" for="calc-phone-input">WhatsApp cliente (opcional)</label>
             <input id="calc-phone-input" class="input" type="tel" placeholder="Ej. 11 2753-7869" />
           </div>
         </div>

         <div class="grid-2">
           <button type="button" class="btn btn-whatsapp" id="calc-send-wa-btn">💬 Enviar por WhatsApp</button>
           <button type="button" class="btn btn-primary" id="calc-create-order-btn">📋 Crear Orden con este monto</button>
         </div>
       </div>`,
      () => {
        const partIn = document.getElementById('calc-part-input');
        const laborIn = document.getElementById('calc-labor-input');
        const feeIn = document.getElementById('calc-fee-input');
        const titleIn = document.getElementById('calc-title-input');
        const phoneIn = document.getElementById('calc-phone-input');
        const resultBox = document.getElementById('calc-live-result');
        const chipsBox = document.getElementById('calc-preset-chips');

        function refreshResultAndChips() {
          if (resultBox) resultBox.innerHTML = renderResultHtml();
          if (chipsBox) {
            chipsBox.querySelectorAll('[data-calc-preset]').forEach((btn) => {
              const id = btn.getAttribute('data-calc-preset');
              const p = DEFAULT_PAYMENT_CALCULATOR_PRESETS.find((x) => x.id === id);
              btn.classList.toggle('active', id === selectedId);
              if (p) btn.textContent = `${p.label} (${rates[id]}%)`;
            });
          }
        }

        partIn.addEventListener('input', (e) => {
          partCostStr = e.target.value;
          refreshResultAndChips();
        });
        laborIn.addEventListener('input', (e) => {
          laborCostStr = e.target.value;
          refreshResultAndChips();
        });
        titleIn.addEventListener('input', (e) => {
          titleStr = e.target.value;
        });
        phoneIn.addEventListener('input', (e) => {
          phoneStr = e.target.value;
        });
        feeIn.addEventListener('input', (e) => {
          const val = Math.min(95, Math.max(0, parseFloat(e.target.value) || 0));
          rates = saveCustomFeeRate(selectedId, val);
          refreshResultAndChips();
        });

        chipsBox.querySelectorAll('[data-calc-preset]').forEach((btn) => {
          btn.addEventListener('click', () => {
            selectedId = btn.getAttribute('data-calc-preset');
            feeIn.value = String(rates[selectedId]);
            refreshResultAndChips();
          });
        });

        document.getElementById('calc-reset-fees-btn').addEventListener('click', () => {
          rates = resetCustomFeeRates();
          feeIn.value = String(rates[selectedId]);
          refreshResultAndChips();
          showToast('Comisiones restauradas a valores sugeridos.');
        });

        document.getElementById('calc-send-wa-btn').addEventListener('click', () => {
          const preset = currentPreset();
          const res = computeCurrentResult();
          if (res.totalToCharge <= 0) {
            showToast('Ingresa el costo del repuesto o mano de obra primero.', 'error');
            return;
          }
          const msg = buildBudgetQuoteWhatsAppMessage({
            deviceOrRepairTitle: titleStr,
            paymentLabel: preset.label,
            result: res,
            currency: cur
          });
          const digits = formatearTelefonoWhatsApp(phoneStr);
          const url = digits
            ? `https://api.whatsapp.com/send?phone=${digits}&text=${encodeURIComponent(msg)}`
            : `https://api.whatsapp.com/send?text=${encodeURIComponent(msg)}`;
          window.open(url, '_blank', 'noopener,noreferrer');
        });

        document.getElementById('calc-create-order-btn').addEventListener('click', () => {
          const preset = currentPreset();
          const res = computeCurrentResult();
          const note = `Presupuesto calculado (${preset.label}, ${res.feePercent}%): Total ${formatCurrency(res.totalToCharge, cur)}${
            res.installments > 1 ? ` (${res.installments} cuotas de ${formatCurrency(res.installmentAmount, cur)})` : ''
          }`;
          closeModal();
          startNewOrder(null, {
            estimatedBudget: res.totalToCharge,
            internalPartCost: res.partCost,
            reportedIssue: titleStr.trim(),
            repairNotes: note
          });
        });
      }
    );
  }

  async function performPublicOrderLookup(rawCode) {
    const cleanCode = String(rawCode || '').trim().toUpperCase();
    ui.trackingQuery = cleanCode;
    ui.trackingSearched = true;
    ui.trackingError = '';
    if (!cleanCode) {
      ui.trackingResult = null;
      ui.trackingError = 'Ingresa el código de tu orden (ej. ORD-K9P2).';
      if (ui.activeTab === 'tracking') render();
      return;
    }

    ui.trackingBusy = true;
    if (ui.activeTab === 'tracking') render();

    try {
      const localMatch = (state.orders || []).find(
        (o) => String(o.orderCode || '').trim().toUpperCase() === cleanCode
      );
      let publicInfo = null;
      const validationErr = validateCloudConfig(cloudConfig);
      if (!validationErr && navigator.onLine !== false) {
        const req = buildSupabasePublicOrderFetchRequest(cloudConfig, cleanCode);
        try {
          const resp = await fetch(req.url, req.options);
          if (resp.ok) {
            const rows = await resp.json();
            if (Array.isArray(rows) && rows.length > 0) {
              publicInfo = filterPublicOrderData(rows[0]);
            }
          }
        } catch (_netErr) {
          // Fallback to local state if offline or unreachable
        }
      }
      if (!publicInfo && localMatch) {
        publicInfo = filterPublicOrderData(localMatch);
      }
      if (publicInfo) {
        ui.trackingResult = publicInfo;
        ui.trackingError = '';
      } else {
        ui.trackingResult = null;
        ui.trackingError = `No encontramos ninguna orden activa con el código "${cleanCode}". Verifica el código en tu comprobante.`;
      }
    } finally {
      ui.trackingBusy = false;
      if (ui.activeTab === 'tracking') render();
    }
  }

  function renderPublicTracking(container) {
    const cur = state.settings.currency || '$';
    const res = ui.trackingResult;

    container.innerHTML = `
      <div class="stack" style="max-width:760px;margin:0 auto;">
        <div class="card-header-row">
          <button type="button" class="btn btn-outline btn-compact" id="tracking-back-btn">← Volver al taller</button>
          <span class="badge badge-diagnostico">Modo Mostrador · Vista Pública</span>
        </div>

        <div class="tracking-hero-card">
          <div style="font-size:1.25rem;font-weight:900;">🔍 Consultar mi Reparación</div>
          <div style="font-size:0.88rem;color:#DBEAFE;">
            Ingresa el código de tu orden (ej. <strong class="mono">ORD-AB12</strong>) para ver el estado en tiempo real sin necesidad de iniciar sesión.
          </div>
          <form id="public-tracking-form" style="display:flex;gap:8px;flex-wrap:wrap;margin-top:6px;">
            <input
              id="public-tracking-input"
              class="input mono"
              style="flex:1;min-width:190px;text-transform:uppercase;background:#FFFFFF;color:#0F172A;"
              placeholder="Ej. ORD-K9P2"
              value="${escapeHtml(ui.trackingQuery)}"
              required
            />
            <button type="submit" class="btn btn-emerald" id="public-tracking-submit" ${ui.trackingBusy ? 'disabled' : ''}>
              ${ui.trackingBusy ? '⏳ Buscando...' : '🔎 Consultar orden'}
            </button>
          </form>
        </div>

        ${
          ui.trackingError
            ? `<div class="sync-feedback sync-feedback-err">${escapeHtml(ui.trackingError)}</div>`
            : ''
        }

        ${
          res
            ? `
          <div class="card stack">
            <div class="card-header-row">
              <div>
                <div class="meta-item-label">ORDEN DE REPARACIÓN</div>
                <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;margin-top:2px;">
                  <span class="badge badge-code" style="font-size:0.95rem;">${escapeHtml(res.orderCode)}</span>
                  <span class="badge badge-diagnostico">${escapeHtml(res.statusLabel)}</span>
                </div>
              </div>
              <div style="text-align:right;">
                <div class="meta-item-label">Equipo / Modelo</div>
                <div style="font-weight:800;font-size:1.05rem;">${escapeHtml(res.deviceModel || 'Equipo en taller')}</div>
              </div>
            </div>

            ${
              res.waitingPartNote
                ? `<div class="trial-expired-banner">📦 ${escapeHtml(res.waitingPartNote)}</div>`
                : ''
            }

            <div>
              <div class="meta-item-label">Progreso de tu reparación</div>
              <div class="tracking-stepper">
                ${PUBLIC_TRACKING_STEPS.map((stepLabel, idx) => {
                  const stepNum = idx + 1;
                  const stateCls =
                    res.progressStage > stepNum ? 'is-done' : res.progressStage === stepNum ? 'is-active' : '';
                  const iconText = res.progressStage > stepNum ? '✓' : String(stepNum);
                  return `
                    <div class="tracking-step ${stateCls}">
                      <span class="tracking-step-dot">${iconText}</span>
                      <span class="tracking-step-label">${escapeHtml(stepLabel)}</span>
                    </div>
                  `;
                }).join('')}
              </div>
            </div>

            <div class="card-subtle">
              <div class="meta-item-label">Falla reportada</div>
              <div style="font-weight:700;margin-top:3px;">${escapeHtml(res.reportedIssue || 'Revisión técnica general')}</div>
            </div>

            <div class="grid-3">
              <div class="card-subtle">
                <div class="meta-item-label">Presupuesto total</div>
                <div class="meta-item-value mono">${formatCurrency(res.estimatedBudget, cur)}</div>
              </div>
              <div class="card-subtle">
                <div class="meta-item-label">Estado de pago</div>
                <div class="meta-item-value">${escapeHtml(res.paymentLabel)} · Saldo: <span class="mono">${formatCurrency(res.remainingBalance, cur)}</span></div>
              </div>
              <div class="card-subtle">
                <div class="meta-item-label">Entrega estimada</div>
                <div class="meta-item-value">${res.estimatedDeliveryMillis ? formatDate(res.estimatedDeliveryMillis) : 'A confirmar'}</div>
              </div>
            </div>

            ${
              res.createdAtMillis
                ? `<div class="muted" style="font-size:0.8rem;">Fecha de ingreso: ${formatDateTime(res.createdAtMillis)}</div>`
                : ''
            }
          </div>
        `
            : !ui.trackingSearched && !ui.trackingBusy
              ? `<div class="card" style="text-align:center;padding:24px;">
                   <div style="font-size:1.8rem;margin-bottom:6px;">📱🔧</div>
                   <div style="font-weight:800;">Consulta rápida para clientes</div>
                   <p class="muted" style="margin:6px 0 0;">Solo mostramos datos públicos de la reparación (equipo, progreso, falla y presupuesto), protegiendo datos privados y contraseñas.</p>
                 </div>`
              : ''
        }
      </div>
    `;

    document.getElementById('tracking-back-btn').addEventListener('click', () => {
      ui.trackingPublicMode = false;
      switchNav('orders');
    });

    document.getElementById('public-tracking-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const inputEl = document.getElementById('public-tracking-input');
      performPublicOrderLookup(inputEl ? inputEl.value : '');
    });
  }

  // ==================== Root Render & Bootstrap ====================
  function render() {
    renderNav();
    updateTopBar();
    const container = document.getElementById('main-content');
    if (!container) return;

    if (ui.editingOrderId !== null) {
      renderOrderForm(container);
      return;
    }
    if (ui.selectedOrderId !== null) {
      renderOrderDetail(container);
      return;
    }

    switch (ui.activeTab) {
      case 'orders':
        renderOrdersDashboard(container);
        break;
      case 'inventory':
        renderInventory(container);
        break;
      case 'reports':
        renderReportsAndCash(container);
        break;
      case 'guides':
        renderGuides(container);
        break;
      case 'settings':
        renderSettings(container);
        break;
      case 'tracking':
        renderPublicTracking(container);
        break;
      default:
        renderOrdersDashboard(container);
    }
  }

  function updateNetworkIndicator() {
    const pill = document.getElementById('network-status-pill');
    if (!pill) return;
    if (navigator.onLine) {
      pill.textContent = 'En línea';
      pill.className = 'status-pill status-online';
    } else {
      pill.textContent = 'Offline (Local)';
      pill.className = 'status-pill status-offline';
    }
  }

  function registerServiceWorker() {
    if (!('serviceWorker' in navigator)) return;
    navigator.serviceWorker
      .register('./sw.js', { scope: './' })
      .then(() => {
        const badge = document.getElementById('sidebar-offline-badge');
        if (badge) badge.textContent = 'Offline Activo (PWA)';
      })
      .catch(() => {
        // Ignore registration errors on unsupported file:// origins
      });
  }

  // ==================== What's New & Guided Post-Update Tour ====================
  function getLastSeenVersion() {
    try {
      return String(localStorage.getItem(LAST_SEEN_VERSION_STORAGE_KEY) || '').trim();
    } catch (_e) {
      return '';
    }
  }

  function saveLastSeenVersion(ver) {
    try {
      localStorage.setItem(LAST_SEEN_VERSION_STORAGE_KEY, String(ver || APP_VERSION).trim());
    } catch (_e) {
      // Ignore storage quota/private mode errors
    }
  }

  function navigateToWhatsNewTarget(targetAction) {
    saveLastSeenVersion(APP_VERSION);
    closeModal();
    ui.selectedOrderId = null;
    ui.editingOrderId = null;

    if (targetAction === 'account_vip') {
      openAccountVipModal(isAuthLoggedIn(authSession) ? 'vip' : 'account');
      return;
    }
    if (targetAction === 'settings_admin' || targetAction === 'settings_feedback' || targetAction === 'settings_whatsnew' || targetAction === 'settings_tutorial') {
      ui.activeTab = 'settings';
      render();
      const targetId =
        targetAction === 'settings_admin'
          ? 'settings-admin-access-btn'
          : targetAction === 'settings_feedback'
            ? 'settings-feedback-card'
            : targetAction === 'settings_tutorial'
              ? 'open-tutorial-btn'
              : 'open-whatsnew-btn';
      setTimeout(() => {
        const el = document.getElementById(targetId);
        if (el && typeof el.scrollIntoView === 'function') {
          el.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
      }, 60);
      return;
    }
    if (targetAction === 'settings_ai_engine') {
      ui.activeTab = 'settings';
      render();
      setTimeout(() => {
        const el = document.getElementById('settings-ai-engine-card');
        if (el && typeof el.scrollIntoView === 'function') {
          el.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
      }, 60);
      return;
    }
    if (targetAction === 'guides_ai_assistant') {
      ui.activeTab = 'guides';
      ui.guidesSubTab = 'ai_assistant';
      render();
      return;
    }
    if (targetAction === 'guides_model_identifier') {
      ui.activeTab = 'guides';
      ui.guidesSubTab = 'model_id';
      render();
      return;
    }
    if (targetAction === 'guides_codes_imei') {
      ui.activeTab = 'guides';
      ui.guidesSubTab = 'codes_imei';
      ui.codesImeiInnerTab = 'codes';
      render();
      return;
    }
    if (targetAction === 'inventory' || targetAction === 'reports' || targetAction === 'guides' || targetAction === 'orders') {
      ui.activeTab = targetAction;
      render();
      return;
    }
    ui.activeTab = 'orders';
    render();
  }

  function openWhatsNewModal(remoteBody) {
    const report = buildWhatsNewReport(APP_VERSION, remoteBody);
    const html = `
      <div class="stack whatsnew-shell">
        <div class="whatsnew-hero">
          <div class="badge badge-listo" style="align-self:flex-start;">Versión v${escapeHtml(report.version)}</div>
          <div class="whatsnew-headline">${escapeHtml(report.headline)}</div>
        </div>

        <div class="whatsnew-section whatsnew-sec-fixes">
          <div class="whatsnew-sec-title">🔧 Qué se arregló</div>
          <ul class="whatsnew-list">
            ${report.fixes.map((item) => `<li>${escapeHtml(item)}</li>`).join('')}
          </ul>
        </div>

        <div class="whatsnew-section whatsnew-sec-features">
          <div class="whatsnew-sec-title">✨ Nuevas funciones</div>
          <ul class="whatsnew-list">
            ${report.features.map((item) => `<li>${escapeHtml(item)}</li>`).join('')}
          </ul>
        </div>

        ${
          report.locationChanges && report.locationChanges.length
            ? `<div class="whatsnew-section whatsnew-sec-locations">
                 <div class="whatsnew-sec-title">📍 Cambios de ubicación</div>
                 <div class="stack" style="gap:8px;">
                   ${report.locationChanges
                     .map(
                       (loc, idx) => `
                     <div class="whatsnew-location-item">
                       <div style="font-weight:800;font-size:0.88rem;color:var(--ink);">${escapeHtml(loc.title)}</div>
                       <div class="whatsnew-location-path">
                         Antes estaba en <strong>${escapeHtml(loc.fromLocation)}</strong> → Ahora está en <strong>${escapeHtml(loc.toLocation)}</strong>
                       </div>
                       <button type="button" class="btn btn-outline-primary btn-compact whatsnew-go-btn" data-wn-loc-idx="${idx}" style="align-self:flex-start;margin-top:4px;">
                         Ir ahora →
                       </button>
                     </div>`
                     )
                     .join('')}
                 </div>
               </div>`
            : ''
        }

        <div class="stack" style="gap:8px;padding-top:4px;">
          <button type="button" class="btn btn-primary btn-full" id="whatsnew-start-tour-btn">
            ✨ Ver recorrido rápido de novedades
          </button>
          <button type="button" class="btn btn-outline btn-full" id="whatsnew-dismiss-btn">
            Omitir / Entendido
          </button>
        </div>
      </div>
    `;

    openModal(`¡TallerFix se actualizó a v${report.version}!`, html, () => {
      document.querySelectorAll('[data-wn-loc-idx]').forEach((btn) => {
        btn.addEventListener('click', () => {
          const idx = Number(btn.getAttribute('data-wn-loc-idx'));
          const loc = report.locationChanges[idx];
          if (loc) navigateToWhatsNewTarget(loc.targetAction);
        });
      });

      const tourBtn = document.getElementById('whatsnew-start-tour-btn');
      if (tourBtn) {
        tourBtn.addEventListener('click', () => {
          saveLastSeenVersion(APP_VERSION);
          closeModal();
          startSpotlightTour('whats_new', 0);
        });
      }

      const dismissBtn = document.getElementById('whatsnew-dismiss-btn');
      if (dismissBtn) {
        dismissBtn.addEventListener('click', () => {
          saveLastSeenVersion(APP_VERSION);
          closeModal();
        });
      }
    });
  }

  // ==================== Interactive Spotlight Tour (Full App & What's New) ====================
  let spotlightTourState = {
    active: false,
    mode: 'full',
    steps: [],
    stepIdx: 0,
    openedTourDraft: false,
    resizeBound: false
  };

  function resolveVisibleSpotlightElement(selectors) {
    if (!Array.isArray(selectors)) return null;
    for (const sel of selectors) {
      const candidates = document.querySelectorAll(sel);
      for (const el of candidates) {
        const r = el.getBoundingClientRect();
        if (r && r.width > 0 && r.height > 0) {
          return el;
        }
      }
    }
    return null;
  }

  function cleanupSpotlightTemporaryViews() {
    if (spotlightTourState.openedTourDraft) {
      if (ui.editingOrderId === 'NEW') {
        ui.editingOrderId = null;
        ui.draftOrder = null;
      }
      spotlightTourState.openedTourDraft = false;
    }
  }

  function navigateForSpotlightStep(step) {
    if (!step) return;
    cleanupSpotlightTemporaryViews();

    if (step.prepareStep === 'open_signature_preview') {
      ui.activeTab = 'orders';
      ui.selectedOrderId = null;
      ui.editingOrderId = 'NEW';
      spotlightTourState.openedTourDraft = true;
      if (!ui.draftOrder) {
        ui.draftOrder = {
          orderCode: 'ORD-DEMO',
          clientName: '',
          clientPhone: '',
          deviceModel: '',
          reportedIssue: '',
          estimatedDeliveryMillis: Date.now() + 86400000,
          estimatedBudget: '',
          internalPartCost: '',
          usedSparePartId: '',
          paymentStatus: 'PENDIENTE',
          advancePaymentAmount: '',
          unlockPinOrPassword: '',
          unlockPattern: [],
          receptionCheck: defaultReceptionCheck(),
          labels: [],
          repairNotes: '',
          ownershipDeclared: true,
          clientSignatureBase64: ''
        };
      }
      render();
      return;
    }

    if (step.prepareStep === 'open_tracking_link_or_btn' && state.orders.length > 0) {
      ui.activeTab = 'orders';
      ui.editingOrderId = null;
      ui.selectedOrderId = state.orders[0].id;
      render();
      return;
    }

    ui.editingOrderId = null;
    ui.selectedOrderId = null;
    if (step.tab) {
      ui.activeTab = step.tab;
    }
    if (step.inventorySubTab) {
      ui.inventorySubTab = step.inventorySubTab;
    }
    if (step.guidesSubTab) {
      ui.guidesSubTab = step.guidesSubTab;
    }
    if (step.codesImeiInnerTab) {
      ui.codesImeiInnerTab = step.codesImeiInnerTab;
    }
    if (step.reportsSubTab) {
      ui.reportsSubTab = step.reportsSubTab;
    }
    render();
  }

  function positionSpotlightElements(step) {
    if (!spotlightTourState.active) return;
    const rootEl = document.getElementById('spotlight-tour-root');
    const blockerEl = document.getElementById('spotlight-click-blocker');
    const holeEl = document.getElementById('spotlight-hole');
    const popoverEl = document.getElementById('spotlight-popover');
    if (!rootEl || !blockerEl || !holeEl || !popoverEl) return;

    const targetEl = resolveVisibleSpotlightElement(step && step.selectors);
    const popRect = popoverEl.getBoundingClientRect();
    const vw = window.innerWidth || document.documentElement.clientWidth || 390;
    const vh = window.innerHeight || document.documentElement.clientHeight || 800;

    if (!targetEl) {
      holeEl.style.display = 'none';
      blockerEl.classList.add('dimmed-fallback');
      popoverEl.style.left = `${Math.max(12, Math.round((vw - popRect.width) / 2))}px`;
      popoverEl.style.top = `${Math.max(16, Math.round((vh - popRect.height) / 2))}px`;
      return;
    }

    blockerEl.classList.remove('dimmed-fallback');
    holeEl.style.display = 'block';

    const rect = targetEl.getBoundingClientRect();
    const pad = 8;
    const hLeft = Math.max(4, Math.round(rect.left - pad));
    const hTop = Math.max(4, Math.round(rect.top - pad));
    const hWidth = Math.min(vw - hLeft - 4, Math.max(36, Math.round(rect.width + pad * 2)));
    const hHeight = Math.min(vh - hTop - 4, Math.max(32, Math.round(rect.height + pad * 2)));

    holeEl.style.left = `${hLeft}px`;
    holeEl.style.top = `${hTop}px`;
    holeEl.style.width = `${hWidth}px`;
    holeEl.style.height = `${hHeight}px`;

    const hBottom = hTop + hHeight;
    const spaceBelow = vh - hBottom - 16;
    const spaceAbove = hTop - 16;
    let pTop;
    if (spaceBelow >= popRect.height || spaceBelow >= spaceAbove) {
      pTop = Math.min(vh - popRect.height - 12, hBottom + 12);
    } else {
      pTop = Math.max(12, hTop - popRect.height - 12);
    }
    pTop = Math.max(12, Math.min(vh - popRect.height - 12, Math.round(pTop)));

    const centerX = hLeft + hWidth / 2;
    let pLeft = Math.round(centerX - popRect.width / 2);
    pLeft = Math.max(12, Math.min(vw - popRect.width - 12, pLeft));

    popoverEl.style.left = `${pLeft}px`;
    popoverEl.style.top = `${pTop}px`;
  }

  function renderSpotlightTourStep() {
    const steps = spotlightTourState.steps;
    if (!steps || !steps.length) {
      closeSpotlightTour();
      return;
    }
    const idx = Math.max(0, Math.min(steps.length - 1, spotlightTourState.stepIdx));
    spotlightTourState.stepIdx = idx;
    const step = steps[idx];
    const isFirst = idx === 0;
    const isLast = idx === steps.length - 1;

    navigateForSpotlightStep(step);

    const pillEl = document.getElementById('spotlight-step-pill');
    const bodyEl = document.getElementById('spotlight-popover-body');
    const dotsEl = document.getElementById('spotlight-dots');
    const footerEl = document.getElementById('spotlight-popover-footer');
    if (!pillEl || !bodyEl || !dotsEl || !footerEl) return;

    pillEl.textContent = `Paso ${idx + 1} de ${steps.length}`;
    bodyEl.innerHTML = `
      <span class="badge ${spotlightTourState.mode === 'whats_new' ? 'badge-listo' : 'badge-diagnostico'}" style="align-self:flex-start;">
        ${escapeHtml(step.badge || '')}
      </span>
      <h3 id="spotlight-title" class="spotlight-title">${escapeHtml(step.title || '')}</h3>
      <p class="spotlight-desc">${escapeHtml(step.description || '')}</p>
    `;

    dotsEl.innerHTML = steps
      .map(
        (_s, i) =>
          `<button type="button" class="onboarding-dot ${i === idx ? 'active' : ''}" data-spot-dot="${i}" aria-label="Paso ${i + 1}"></button>`
      )
      .join('');

    dotsEl.querySelectorAll('[data-spot-dot]').forEach((dot) => {
      dot.addEventListener('click', () => {
        spotlightTourState.stepIdx = Number(dot.getAttribute('data-spot-dot'));
        renderSpotlightTourStep();
      });
    });

    footerEl.innerHTML = `
      ${!isFirst ? '<button type="button" class="btn btn-outline" id="spotlight-prev-btn" style="flex:1;">← Anterior</button>' : ''}
      ${
        !isLast
          ? '<button type="button" class="btn btn-primary" id="spotlight-next-btn" style="flex:1.4;">Siguiente →</button>'
          : '<button type="button" class="btn btn-emerald" id="spotlight-finish-btn" style="flex:1.5;">¡Finalizar!</button>'
      }
    `;

    const prevBtn = document.getElementById('spotlight-prev-btn');
    if (prevBtn) {
      prevBtn.addEventListener('click', () => {
        if (spotlightTourState.stepIdx > 0) {
          spotlightTourState.stepIdx -= 1;
          renderSpotlightTourStep();
        }
      });
    }
    const nextBtn = document.getElementById('spotlight-next-btn');
    if (nextBtn) {
      nextBtn.addEventListener('click', () => {
        if (spotlightTourState.stepIdx < steps.length - 1) {
          spotlightTourState.stepIdx += 1;
          renderSpotlightTourStep();
        }
      });
    }
    const finishBtn = document.getElementById('spotlight-finish-btn');
    if (finishBtn) {
      finishBtn.addEventListener('click', closeSpotlightTour);
    }

    const targetEl = resolveVisibleSpotlightElement(step.selectors);
    if (targetEl && typeof targetEl.scrollIntoView === 'function') {
      try {
        targetEl.scrollIntoView({ behavior: 'auto', block: 'center', inline: 'nearest' });
      } catch (_e) {
        targetEl.scrollIntoView();
      }
    }

    requestAnimationFrame(() => {
      positionSpotlightElements(step);
      setTimeout(() => positionSpotlightElements(step), 80);
    });
  }

  function closeSpotlightTour() {
    if (spotlightTourState.mode === 'full') {
      markTutorialCompleted();
    }
    saveLastSeenVersion(APP_VERSION);
    spotlightTourState.active = false;
    cleanupSpotlightTemporaryViews();
    const rootEl = document.getElementById('spotlight-tour-root');
    if (rootEl) rootEl.classList.add('hidden');
    ui.activeTab = 'orders';
    ui.selectedOrderId = null;
    ui.editingOrderId = null;
    render();
  }

  function startSpotlightTour(mode, startIdx) {
    const resolvedMode = mode === 'whats_new' ? 'whats_new' : 'full';
    const steps =
      resolvedMode === 'whats_new'
        ? buildWhatsNewReport(APP_VERSION).tourSteps
        : FULL_SPOTLIGHT_TOUR_STEPS;
    if (!steps || !steps.length) return;

    closeModal();
    spotlightTourState.active = true;
    spotlightTourState.mode = resolvedMode;
    spotlightTourState.steps = steps;
    spotlightTourState.stepIdx = Math.max(0, Math.min(steps.length - 1, startIdx || 0));

    if (!spotlightTourState.resizeBound) {
      spotlightTourState.resizeBound = true;
      const skipBtn = document.getElementById('spotlight-skip-btn');
      if (skipBtn) skipBtn.addEventListener('click', closeSpotlightTour);
      window.addEventListener('resize', () => {
        if (spotlightTourState.active) {
          positionSpotlightElements(spotlightTourState.steps[spotlightTourState.stepIdx]);
        }
      });
      window.addEventListener(
        'scroll',
        () => {
          if (spotlightTourState.active) {
            positionSpotlightElements(spotlightTourState.steps[spotlightTourState.stepIdx]);
          }
        },
        true
      );
    }

    const rootEl = document.getElementById('spotlight-tour-root');
    if (rootEl) rootEl.classList.remove('hidden');
    renderSpotlightTourStep();
  }

  function openWhatsNewTour(report, startIdx) {
    startSpotlightTour('whats_new', startIdx || 0);
  }

  async function openAdminReportsModal() {
    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) {
      openModal(
        'Reportes de usuarios',
        `<div class="sync-feedback sync-feedback-err">${escapeHtml(validationErr)}</div>`
      );
      return;
    }

    accountRuntime.adminReportsBusy = true;
    accountRuntime.adminReportsError = '';
    openModal(
      'Reportes de usuarios',
      `<div class="muted" style="padding:12px 0;text-align:center;">⏳ Consultando reportes en Supabase...</div>`
    );

    try {
      const req = buildSupabaseReportsFetchRequest(cloudConfig);
      const res = await fetch(req.url, req.options);
      const text = await res.text();
      accountRuntime.adminReportsBusy = false;
      if (!res.ok) {
        openModal(
          'Reportes de usuarios',
          `<div class="sync-feedback sync-feedback-err">Error HTTP ${res.status} al cargar reportes: ${escapeHtml(text.slice(0, 140))}</div>`
        );
        return;
      }
      const rows = text ? JSON.parse(text) : [];
      accountRuntime.adminReportsList = Array.isArray(rows) ? rows : [];
      const listHtml =
        accountRuntime.adminReportsList.length === 0
          ? `<div class="muted" style="padding:14px 0;text-align:center;">Todavía no hay reportes de usuarios registrados.</div>`
          : `<div class="stack" style="gap:10px;">
               ${accountRuntime.adminReportsList
                 .map((r) => {
                   const dateStr = r.created_at ? formatDateTime(new Date(r.created_at).getTime()) : '';
                   return `
                     <div class="admin-report-item">
                       <div class="card-header-row" style="gap:6px;">
                         <span class="badge badge-diagnostico">${escapeHtml(r.categoria || 'General')}</span>
                         <span class="muted" style="font-size:0.75rem;">${escapeHtml(dateStr)}</span>
                       </div>
                       <div style="font-size:0.9rem;font-weight:700;color:var(--ink);margin-top:6px;white-space:pre-wrap;">${escapeHtml(r.mensaje || '')}</div>
                       <div class="muted" style="font-size:0.75rem;margin-top:6px;">
                         👤 ${escapeHtml(r.email_usuario || 'Invitado')} · v${escapeHtml(r.version_app || '?')} · ${escapeHtml(r.dispositivo || '')}
                       </div>
                     </div>`;
                 })
                 .join('')}
             </div>`;
      openModal(`Reportes de usuarios (${accountRuntime.adminReportsList.length})`, listHtml);
    } catch (err) {
      accountRuntime.adminReportsBusy = false;
      openModal(
        'Reportes de usuarios',
        `<div class="sync-feedback sync-feedback-err">Sin conexión: ${escapeHtml((err && err.message) || 'error de red')}</div>`
      );
    }
  }

  // ==================== Onboarding Tutorial (6 Steps) ====================
  let onboardingStepIndex = 0;

  function isTutorialCompleted() {
    try {
      return localStorage.getItem(TUTORIAL_STORAGE_KEY) === 'true';
    } catch (_e) {
      return false;
    }
  }

  function markTutorialCompleted() {
    try {
      localStorage.setItem(TUTORIAL_STORAGE_KEY, 'true');
      if (!getLastSeenVersion()) {
        saveLastSeenVersion(APP_VERSION);
      }
    } catch (_e) {
      // Ignore storage quota/private mode errors
    }
  }

  function closeOnboardingTutorial() {
    markTutorialCompleted();
    const rootEl = document.getElementById('onboarding-root');
    if (rootEl) rootEl.classList.add('hidden');
  }

  function renderOnboardingStep() {
    const step = TUTORIAL_STEPS[onboardingStepIndex] || TUTORIAL_STEPS[0];
    const total = TUTORIAL_STEPS.length;
    const isFirst = onboardingStepIndex === 0;
    const isLast = onboardingStepIndex === total - 1;

    const pillEl = document.getElementById('onboarding-step-pill');
    const bodyEl = document.getElementById('onboarding-body');
    const dotsEl = document.getElementById('onboarding-dots');
    const footerEl = document.getElementById('onboarding-footer');
    if (!pillEl || !bodyEl || !dotsEl || !footerEl) return;

    pillEl.textContent = `Paso ${onboardingStepIndex + 1} de ${total}`;

    bodyEl.innerHTML = `
      <div class="onboarding-icon-circle" style="background:${step.accentBg};color:${step.accentColor};border-color:${step.accentColor}44;">
        ${step.icon}
      </div>
      <span class="onboarding-badge" style="background:${step.accentBg};color:${step.accentColor};">${escapeHtml(step.badge)}</span>
      <h2 id="onboarding-title" class="onboarding-title">${escapeHtml(step.title)}</h2>
      <p class="onboarding-desc">${escapeHtml(step.description)}</p>
      <div class="onboarding-highlights">
        ${step.highlights.map((h) => `<div>✓ ${escapeHtml(h)}</div>`).join('')}
      </div>
    `;

    dotsEl.innerHTML = TUTORIAL_STEPS.map(
      (_s, idx) =>
        `<button type="button" class="onboarding-dot ${idx === onboardingStepIndex ? 'active' : ''}" data-onb-dot="${idx}" aria-label="Ir al paso ${idx + 1}"></button>`
    ).join('');

    dotsEl.querySelectorAll('[data-onb-dot]').forEach((dot) => {
      dot.addEventListener('click', () => {
        onboardingStepIndex = Number(dot.getAttribute('data-onb-dot'));
        renderOnboardingStep();
      });
    });

    footerEl.innerHTML = `
      ${
        !isFirst
          ? `<button type="button" class="btn btn-outline" id="onboarding-prev-btn" style="flex:1;">← Anterior</button>`
          : ''
      }
      ${
        !isLast
          ? `<button type="button" class="btn btn-primary" id="onboarding-next-btn" style="flex:1.4;">Siguiente →</button>`
          : `<button type="button" class="btn btn-emerald" id="onboarding-finish-btn" style="flex:1.6;">¡Empezar a usar TallerFix!</button>`
      }
    `;

    const prevBtn = document.getElementById('onboarding-prev-btn');
    if (prevBtn) {
      prevBtn.addEventListener('click', () => {
        if (onboardingStepIndex > 0) {
          onboardingStepIndex -= 1;
          renderOnboardingStep();
        }
      });
    }

    const nextBtn = document.getElementById('onboarding-next-btn');
    if (nextBtn) {
      nextBtn.addEventListener('click', () => {
        if (onboardingStepIndex < total - 1) {
          onboardingStepIndex += 1;
          renderOnboardingStep();
        }
      });
    }

    const finishBtn = document.getElementById('onboarding-finish-btn');
    if (finishBtn) {
      finishBtn.addEventListener('click', closeOnboardingTutorial);
    }
  }

  function openOnboardingTutorial(startIndex) {
    onboardingStepIndex = Math.max(0, Math.min(TUTORIAL_STEPS.length - 1, startIndex || 0));
    const rootEl = document.getElementById('onboarding-root');
    if (!rootEl) return;
    renderOnboardingStep();
    rootEl.classList.remove('hidden');
  }

  function setupOnboardingInteractions() {
    const skipBtn = document.getElementById('onboarding-skip-btn');
    if (skipBtn) skipBtn.addEventListener('click', closeOnboardingTutorial);

    const card = document.getElementById('onboarding-card');
    if (card) {
      let touchStartX = null;
      card.addEventListener('touchstart', (e) => {
        touchStartX = e.changedTouches && e.changedTouches[0] ? e.changedTouches[0].clientX : null;
      }, { passive: true });
      card.addEventListener('touchend', (e) => {
        if (touchStartX == null || !e.changedTouches || !e.changedTouches[0]) return;
        const dx = e.changedTouches[0].clientX - touchStartX;
        touchStartX = null;
        if (Math.abs(dx) < 48) return;
        if (dx < 0 && onboardingStepIndex < TUTORIAL_STEPS.length - 1) {
          onboardingStepIndex += 1;
          renderOnboardingStep();
        } else if (dx > 0 && onboardingStepIndex > 0) {
          onboardingStepIndex -= 1;
          renderOnboardingStep();
        }
      }, { passive: true });
    }
  }

  document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('desktop-new-order-btn').addEventListener('click', () => startNewOrder(null));
    document.getElementById('mobile-new-order-btn').addEventListener('click', () => startNewOrder(null));
    const topTrackBtn = document.getElementById('topbar-track-order-btn');
    if (topTrackBtn) {
      topTrackBtn.addEventListener('click', () => switchNav('tracking'));
    }
    const topAccBtn = document.getElementById('topbar-account-vip-btn');
    if (topAccBtn) {
      topAccBtn.addEventListener('click', () => openAccountVipModal(isAuthLoggedIn(authSession) ? 'vip' : 'account'));
    }
    document.getElementById('modal-close-btn').addEventListener('click', closeModal);
    document.getElementById('modal-root').addEventListener('click', (e) => {
      if (e.target.id === 'modal-root') closeModal();
    });

    const initialTrackingRoute = parseInitialTrackingRoute(window.location.search, window.location.hash);
    if (initialTrackingRoute.isTrackingRoute) {
      ui.activeTab = 'tracking';
      ui.trackingPublicMode = true;
      ui.trackingQuery = initialTrackingRoute.orderCode || '';
    }

    window.addEventListener('hashchange', () => {
      const route = parseInitialTrackingRoute(window.location.search, window.location.hash);
      if (route.isTrackingRoute) {
        ui.activeTab = 'tracking';
        ui.selectedOrderId = null;
        ui.editingOrderId = null;
        if (route.orderCode) {
          performPublicOrderLookup(route.orderCode);
        } else {
          render();
        }
      }
    });

    setupOnboardingInteractions();
    window.addEventListener('online', () => {
      updateNetworkIndicator();
      if (!isVipActive(vipLicense) && !validateCloudConfig(cloudConfig)) {
        ensureOrCheckFreeTrial().then(() => render());
      }
      if (hasProAccess(vipLicense) && !validateCloudConfig(cloudConfig)) {
        syncWithSupabase({ manual: false });
      }
    });
    window.addEventListener('offline', updateNetworkIndicator);
    updateNetworkIndicator();
    registerServiceWorker();
    render();

    if (initialTrackingRoute.isTrackingRoute && initialTrackingRoute.orderCode) {
      performPublicOrderLookup(initialTrackingRoute.orderCode);
    }

    if (!isVipActive(vipLicense) && !validateCloudConfig(cloudConfig) && navigator.onLine !== false) {
      ensureOrCheckFreeTrial().then(() => {
        render();
        if (hasProAccess(vipLicense)) {
          syncWithSupabase({ manual: false });
        }
      });
    } else if (hasProAccess(vipLicense) && !validateCloudConfig(cloudConfig) && navigator.onLine !== false) {
      syncWithSupabase({ manual: false });
    }

    if (!initialTrackingRoute.isTrackingRoute) {
      if (!isTutorialCompleted()) {
        startSpotlightTour('full', 0);
      } else if (shouldShowWhatsNewOnStartup(APP_VERSION, getLastSeenVersion(), true)) {
        openWhatsNewModal();
      }
    }
  });
})(typeof window !== 'undefined' ? window : globalThis);
