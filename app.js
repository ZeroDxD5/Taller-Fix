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
        advancePaymentAmount: Number(o.advancePaymentAmount) || 0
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
        advancePaymentAmount: Math.max(0, Number(dto.advancePaymentAmount) || 0)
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

    return { orders, spareParts, workshopTags, cashMovements };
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
    return lines.join('\n');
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

  // ==================== Supabase Offline-First Cloud Sync ====================
  const CLOUD_SYNC_STORAGE_KEY = 'tallerfix_cloud_sync_v1';
  const DEFAULT_SUPABASE_URL = 'https://cbhvchqjtqrlmvbcfbmh.supabase.co';
  const DEFAULT_TALLER_ID = 'mi_taller';

  function defaultCloudSyncConfig() {
    return {
      supabaseUrl: DEFAULT_SUPABASE_URL,
      supabaseAnonKey: '',
      tallerId: DEFAULT_TALLER_ID,
      lastSyncMillis: 0,
      lastSyncMessage: '',
      pending: {
        ordenes: {},
        repuestos: {},
        caja_movimientos: {}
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
    const p = src.pending && typeof src.pending === 'object' ? src.pending : {};
    return {
      supabaseUrl: url || DEFAULT_SUPABASE_URL,
      supabaseAnonKey: key,
      tallerId,
      lastSyncMillis: Number(src.lastSyncMillis) || 0,
      lastSyncMessage: String(src.lastSyncMessage || ''),
      pending: {
        ordenes: p.ordenes && typeof p.ordenes === 'object' ? { ...p.ordenes } : {},
        repuestos: p.repuestos && typeof p.repuestos === 'object' ? { ...p.repuestos } : {},
        caja_movimientos: p.caja_movimientos && typeof p.caja_movimientos === 'object' ? { ...p.caja_movimientos } : {}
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

  function orderToRemoteDto(order, tallerId, eliminado, overrideUpdatedAt) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const cleanCode = String(order.orderCode || '').trim().toUpperCase();
    const check = defaultReceptionCheck();
    if (order.receptionCheck && typeof order.receptionCheck === 'object') {
      CHECK_ITEMS.forEach((item) => {
        const v = order.receptionCheck[item.key];
        if (CHECK_STATES.includes(v)) check[item.key] = v;
      });
    }
    return {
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
      eliminado: Boolean(eliminado)
    };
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

    const check = defaultReceptionCheck();
    const rawCheck = dto.reception_check || dto.receptionCheck;
    if (rawCheck && typeof rawCheck === 'object') {
      Object.keys(rawCheck).forEach((k) => {
        if (k in check && CHECK_STATES.includes(rawCheck[k])) check[k] = rawCheck[k];
      });
    }
    const rawLabels = Array.isArray(dto.labels) ? dto.labels : [];
    const labels = rawLabels
      .filter((l) => l && String(l.name || '').trim())
      .map((l) => ({
        name: String(l.name).trim(),
        colorOption: validColorKeys.has(l.colorOption) ? l.colorOption : 'BLUE'
      }));
    const rawPattern = Array.isArray(dto.unlock_pattern)
      ? dto.unlock_pattern
      : Array.isArray(dto.unlockPattern)
        ? dto.unlockPattern
        : [];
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
      unlockPattern: rawPattern.filter((n) => Number.isInteger(n) && n >= 0 && n <= 8),
      photoPaths: [],
      usedSparePartId: null,
      usedSparePartName: String(dto.used_spare_part_name != null ? dto.used_spare_part_name : dto.usedSparePartName || ''),
      deliveredAtMillis: deliveredAt,
      labels,
      paymentStatus: validPayKeys.has(payRaw) ? payRaw : 'PENDIENTE',
      advancePaymentAmount: Math.max(
        0,
        Number(dto.advance_payment_amount != null ? dto.advance_payment_amount : dto.advancePaymentAmount) || 0
      )
    };
  }

  function sparePartToRemoteDto(part, tallerId, eliminado, overrideUpdatedAt) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const name = String(part.name || '').trim();
    const compatibleModel = String(part.compatibleModel || '').trim();
    return {
      id: sparePartSyncId(cleanTaller, name, compatibleModel),
      taller_id: cleanTaller,
      nombre: name,
      modelo_compatible: compatibleModel,
      stock: Math.max(0, parseInt(part.stockQuantity, 10) || 0),
      costo_unitario: Math.max(0, Number(part.unitCost) || 0),
      updated_at_millis: overrideUpdatedAt != null ? Number(overrideUpdatedAt) : Number(part.updatedAtMillis) || Date.now(),
      eliminado: Boolean(eliminado)
    };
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

  function cashMovementToRemoteDto(mov, tallerId, eliminado, overrideUpdatedAt) {
    const cleanTaller = String(tallerId || DEFAULT_TALLER_ID).trim() || DEFAULT_TALLER_ID;
    const ts = Number(mov.timestampMillis) || Date.now();
    const amt = Math.max(0, Number(mov.amount) || 0);
    return {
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

  function buildSupabaseFetchRequest(config, table) {
    const cfg = normalizeCloudConfig(config);
    return {
      url: `${cfg.supabaseUrl}/rest/v1/${table}?taller_id=eq.${encodeURIComponent(cfg.tallerId)}&select=*`,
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
        ordersToPushUp.push(orderToRemoteDto(local, cleanTaller, false));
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
        partsToPushUp.push(sparePartToRemoteDto(local, cleanTaller, false));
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
        movementsToPushUp.push(cashMovementToRemoteDto(local, cleanTaller, false));
      }
    });

    return {
      orders: Array.from(orderMap.values()),
      spareParts: Array.from(partMap.values()),
      cashMovements: Array.from(movMap.values()),
      toPushUp: {
        ordenes: ordersToPushUp,
        repuestos: partsToPushUp,
        caja_movimientos: movementsToPushUp
      }
    };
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
    TUTORIAL_STEPS,
    WORKSHOP_TIPS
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
  const cloudSyncRuntime = {
    isSyncing: false,
    statusType: 'idle', // 'idle' | 'syncing' | 'success' | 'error'
    statusMessage: cloudConfig.lastSyncMessage || ''
  };
  const ui = {
    activeTab: 'orders', // 'orders' | 'inventory' | 'reports' | 'guides' | 'settings'
    selectedOrderId: null,
    editingOrderId: null, // null = not editing/creating, 'NEW' = new order, number = editing id
    prefillClient: null,
    dashboardFilter: 'TODAS',
    dashboardSearch: '',
    tipIndex: dayOfYear % WORKSHOP_TIPS.length,
    tipCollapsed: tipCollapsedPref,
    inventorySearch: '',
    reportsSubTab: 'monthly', // 'monthly' | 'cash'
    reportYear: nowDate.getFullYear(),
    reportMonth: nowDate.getMonth(),
    topRankingScope: 'MONTH', // 'MONTH' | 'ALL_TIME'
    cashFilterMode: 'MES', // 'MES' | 'DIA'
    cashDayInput: toDateInputValue(Date.now()),
    activeGuideId: 'BATTERY',
    guideSearch: '',
    draftOrder: null
  };

  function defaultState() {
    return {
      settings: {
        workshopName: 'TallerFix',
        currency: '$'
      },
      orders: [],
      spareParts: [],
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

  async function parseSupabaseErrorResponse(resp, table) {
    let detail = '';
    try {
      const text = await resp.text();
      if (text) {
        try {
          const j = JSON.parse(text);
          detail = j.message || j.error_description || j.error || j.hint || text.slice(0, 140);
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
      const resp = await fetch(req.url, req.options);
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
    const req = buildSupabaseFetchRequest(cloudConfig, table);
    try {
      const resp = await fetch(req.url, req.options);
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
    if (validateCloudConfig(cloudConfig)) return;
    if (!cloudConfig.pending || typeof cloudConfig.pending !== 'object') {
      cloudConfig.pending = { ordenes: {}, repuestos: {}, caja_movimientos: {} };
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
    const dto = orderToRemoteDto(
      order,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : order.updatedAtMillis
    );
    enqueueAndPushSync('ordenes', dto);
  }

  function scheduleSparePartSync(part, eliminado) {
    if (!part || !part.name) return;
    const dto = sparePartToRemoteDto(
      part,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : part.updatedAtMillis
    );
    enqueueAndPushSync('repuestos', dto);
  }

  function scheduleCashMovementSync(movement, eliminado) {
    if (!movement || !movement.description) return;
    const dto = cashMovementToRemoteDto(
      movement,
      cloudConfig.tallerId,
      Boolean(eliminado),
      eliminado ? Date.now() : movement.timestampMillis
    );
    enqueueAndPushSync('caja_movimientos', dto);
  }

  async function syncWithSupabase(opts) {
    const manual = Boolean(opts && opts.manual);
    if (cloudSyncRuntime.isSyncing) return;

    const validationErr = validateCloudConfig(cloudConfig);
    if (validationErr) {
      cloudSyncRuntime.statusType = 'error';
      cloudSyncRuntime.statusMessage = validationErr;
      if (manual) {
        showToast(validationErr, 'error');
        if (ui.activeTab === 'settings') render();
      }
      return;
    }

    cloudSyncRuntime.isSyncing = true;
    cloudSyncRuntime.statusType = 'syncing';
    cloudSyncRuntime.statusMessage = 'Sincronizando con Supabase...';
    if (manual && ui.activeTab === 'settings') render();

    try {
      const tables = ['ordenes', 'repuestos', 'caja_movimientos'];
      for (const table of tables) {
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

      const [ordersRes, partsRes, movsRes] = await Promise.all([
        fetchRowsFromSupabase('ordenes'),
        fetchRowsFromSupabase('repuestos'),
        fetchRowsFromSupabase('caja_movimientos')
      ]);
      if (!ordersRes.ok) throw new Error(ordersRes.error);
      if (!partsRes.ok) throw new Error(partsRes.error);
      if (!movsRes.ok) throw new Error(movsRes.error);

      const merged = mergeRemoteDataIntoLocalState(
        state,
        {
          ordenes: ordersRes.data,
          repuestos: partsRes.data,
          caja_movimientos: movsRes.data
        },
        cloudConfig.tallerId
      );

      state.orders = merged.orders;
      state.spareParts = merged.spareParts;
      state.cashMovements = merged.cashMovements;
      saveState();

      for (const table of tables) {
        const upRows = merged.toPushUp[table] || [];
        if (upRows.length > 0) {
          const resUp = await upsertRowsToSupabase(table, upRows);
          if (!resUp.ok) throw new Error(resUp.error);
        }
      }

      const now = Date.now();
      cloudConfig.lastSyncMillis = now;
      cloudConfig.lastSyncMessage = 'Conectado y sincronizado ✓';
      saveCloudConfig();
      cloudSyncRuntime.statusType = 'success';
      cloudSyncRuntime.statusMessage = 'Conectado y sincronizado ✓';
      if (manual) showToast('Conectado y sincronizado ✓', 'success');
    } catch (err) {
      const msg = (err && err.message) || 'No se pudo sincronizar con Supabase.';
      cloudSyncRuntime.statusType = 'error';
      cloudSyncRuntime.statusMessage = msg;
      cloudConfig.lastSyncMessage = msg;
      saveCloudConfig();
      if (manual) showToast(msg, 'error');
    } finally {
      cloudSyncRuntime.isSyncing = false;
      render();
    }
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

  function openModal(title, htmlContent, onMount) {
    const backdrop = document.getElementById('modal-root');
    document.getElementById('modal-title').textContent = title;
    const body = document.getElementById('modal-body');
    body.innerHTML = htmlContent;
    backdrop.classList.remove('hidden');
    if (typeof onMount === 'function') onMount(body);
  }

  function closeModal() {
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
    { id: 'orders', label: 'Órdenes', icon: '📋' },
    { id: 'inventory', label: 'Inventario', icon: '📦' },
    { id: 'reports', label: 'Reportes', icon: '📊' },
    { id: 'cashShortcut', label: 'Caja', icon: '💵' },
    { id: 'guides', label: 'Guías', icon: '💡' },
    { id: 'settings', label: 'Ajustes', icon: '⚙️' }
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

    sidebar.innerHTML = NAV_ITEMS.map(
      (item) => `
      <button type="button" class="sidebar-nav-btn ${isNavActive(item.id) ? 'active' : ''}" data-nav="${item.id}">
        <span>${item.icon}</span>
        <span>${item.label}</span>
      </button>
    `
    ).join('');

    bottom.innerHTML = NAV_ITEMS.map(
      (item) => `
      <button type="button" class="bottom-nav-btn ${isNavActive(item.id) ? 'active' : ''}" data-nav="${item.id}">
        <span class="bottom-nav-icon">${item.icon}</span>
        <span>${item.label}</span>
      </button>
    `
    ).join('');

    document.querySelectorAll('[data-nav]').forEach((btn) => {
      btn.addEventListener('click', () => switchNav(btn.getAttribute('data-nav')));
    });
  }

  function updateTopBar() {
    const titleEl = document.getElementById('topbar-title');
    const subEl = document.getElementById('topbar-subtitle');
    const workshop = state.settings.workshopName || 'TallerFix';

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
      inventory: ['Inventario', 'Stock de repuestos y costo unitario'],
      reports: [
        ui.reportsSubTab === 'cash' ? 'Caja y Gastos' : 'Reportes Mensuales',
        ui.reportsSubTab === 'cash' ? 'Ingresos extra, gastos y saldo real' : 'Facturación, ganancia neta y Top 5'
      ],
      guides: ['Asistente Técnico', '16 guías de diagnóstico 100% offline'],
      settings: ['Ajustes y Respaldo', 'Exportar/Importar JSON e instalación iOS']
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

    container.innerHTML = `
      <div class="stack">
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
                 <button type="button" class="btn btn-primary" id="empty-new-order-btn">+ Nueva Orden</button>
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
  }

  // ==================== Screen: New / Edit Order Form ====================
  function startNewOrder(prefillClient) {
    const existingCodes = state.orders.map((o) => o.orderCode);
    ui.activeTab = 'orders';
    ui.selectedOrderId = null;
    ui.editingOrderId = 'NEW';
    ui.draftOrder = {
      orderCode: generateOrderCode(existingCodes),
      clientName: prefillClient ? prefillClient.clientName : '',
      clientPhone: prefillClient ? prefillClient.clientPhone : '',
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
      repairNotes: ''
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
      repairNotes: order.repairNotes || ''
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
          <h2 class="section-title">2. Presupuesto, Repuesto y Pago</h2>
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
    document.getElementById('f-delivery-date').addEventListener('change', (e) => (d.estimatedDeliveryMillis = fromDateInputValue(e.target.value)));
    document.getElementById('f-reported-issue').addEventListener('input', (e) => (d.reportedIssue = e.target.value));
    document.getElementById('f-pin').addEventListener('input', (e) => (d.unlockPinOrPassword = e.target.value));
    document.getElementById('f-repair-notes').addEventListener('input', (e) => (d.repairNotes = e.target.value));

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
          advancePaymentAmount: d.paymentStatus === 'SENADO' ? Math.max(0, parseFloat(d.advancePaymentAmount) || 0) : 0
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

          <button type="button" class="btn btn-primary btn-full" id="detail-open-guide-btn">
            💡 Guía de Diagnóstico y Solución (${escapeHtml(detectedGuide ? detectedGuide.shortTitle : 'Ver guía')})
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
            <button type="button" class="btn btn-outline-primary" id="detail-new-for-client-btn">👤 Nueva orden</button>
            <button type="button" class="btn btn-outline" id="detail-print-label-btn">🏷️ Etiqueta / Imprimir</button>
          </div>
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
      ui.activeTab = 'guides';
      ui.selectedOrderId = null;
      render();
    });

    document.getElementById('detail-new-for-client-btn').addEventListener('click', () => startNewOrder(order));

    document.getElementById('detail-print-label-btn').addEventListener('click', () => {
      const printArea = document.getElementById('print-area');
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
          <small>${WARRANTY_TEXT}</small>
        </div>
      `;
      window.print();
    });

    container.querySelectorAll('[data-change-status]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const nextStatus = btn.getAttribute('data-change-status');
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
        showToast('Estado actualizado.');
        render();
      });
    });

    document.getElementById('detail-wa-status-btn').addEventListener('click', () => {
      openWhatsApp(order.clientPhone, buildStatusWhatsAppMessage(order, cur));
    });
    document.getElementById('detail-wa-receipt-btn').addEventListener('click', () => {
      openWhatsApp(order.clientPhone, buildReceiptWhatsAppMessage(order, state.settings.workshopName, cur));
    });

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

  // ==================== Screen: Inventory ====================
  function renderInventory(container) {
    const q = ui.inventorySearch.trim().toLowerCase();
    const cur = state.settings.currency;
    const filtered = [...state.spareParts]
      .filter((p) => !q || p.name.toLowerCase().includes(q) || p.compatibleModel.toLowerCase().includes(q))
      .sort((a, b) => a.stockQuantity - b.stockQuantity || a.name.localeCompare(b.name));

    const lowCount = state.spareParts.filter((p) => p.stockQuantity <= 1).length;

    container.innerHTML = `
      <div class="stack">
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
      </div>
    `;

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

    container.innerHTML = `
      <div class="stack">
        <div class="card-header-row">
          <div class="segmented">
            <button type="button" class="segmented-btn ${ui.reportsSubTab === 'monthly' ? 'active' : ''}" data-rep-tab="monthly">📊 Reportes del Mes</button>
            <button type="button" class="segmented-btn ${ui.reportsSubTab === 'cash' ? 'active' : ''}" data-rep-tab="cash">💵 Caja y Gastos</button>
          </div>
          <div style="display:flex;align-items:center;gap:6px;">
            <button type="button" class="icon-btn" id="month-prev-btn" aria-label="Mes anterior">◀</button>
            <strong style="min-width:140px;text-align:center;">${formatMonthYear(ui.reportYear, ui.reportMonth)}</strong>
            <button type="button" class="icon-btn" id="month-next-btn" aria-label="Mes siguiente">▶</button>
          </div>
        </div>

        ${
          ui.reportsSubTab === 'monthly'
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

  // ==================== Screen: Diagnostic Guides (100% Offline) ====================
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
        <div class="card stack">
          <div class="card-header-row">
            <div>
              <div class="section-title">Asistente de Diagnóstico Técnico (Offline)</div>
              <div class="muted">16 categorías completas con mediciones, herramientas y paso a paso</div>
            </div>
            <span class="badge badge-listo">100% Offline</span>
          </div>
          <input type="search" id="guide-search" class="input" placeholder="Buscar falla (batería, mojado, glass, microsoldadura...)" value="${escapeHtml(ui.guideSearch)}" />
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
      </div>
    `;

    document.getElementById('guide-search').addEventListener('input', (e) => {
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

  // ==================== Screen: Settings & JSON Backup ====================
  function renderSettings(container) {
    const isStandalone =
      window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;

    container.innerHTML = `
      <div class="stack">
        <div class="card stack">
          <h2 class="section-title">Instalación PWA en iPhone (Safari)</h2>
          <p class="muted" style="margin:0;">
            ${
              isStandalone
                ? '✅ TallerFix ya está ejecutándose como aplicación instalada en pantalla de inicio.'
                : 'Para usar TallerFix a pantalla completa y 100% sin internet en iPhone: abre en Safari → toca el botón <strong>Compartir</strong> (cuadrado con flecha) → <strong>Agregar a inicio</strong>.'
            }
          </p>
          <div class="muted">Service Worker: <strong id="sw-status-text">${'serviceWorker' in navigator ? 'Compatible y habilitado' : 'No disponible'}</strong></div>
        </div>

        <div class="card stack">
          <div class="card-header-row">
            <div>
              <h2 class="section-title">Nube / Sincronización Multi-dispositivo</h2>
              <p class="muted" style="margin:2px 0 0;">
                Sincroniza órdenes, repuestos y caja con Supabase manteniendo el funcionamiento 100% offline.
              </p>
            </div>
            <span class="badge ${cloudSyncRuntime.statusType === 'success' ? 'badge-listo' : cloudSyncRuntime.statusType === 'error' ? 'badge-repuesto' : 'badge-recibido'}">
              ${cloudSyncRuntime.isSyncing ? 'Sincronizando...' : cloudSyncRuntime.statusType === 'success' ? 'Conectado ✓' : cloudSyncRuntime.statusType === 'error' ? 'Revisar' : 'Supabase REST'}
            </span>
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

          <button type="button" class="btn btn-primary btn-full" id="cloud-sync-now-btn" ${cloudSyncRuntime.isSyncing ? 'disabled' : ''}>
            ${cloudSyncRuntime.isSyncing ? '⏳ Sincronizando...' : '☁️ Probar conexión y Sincronizar ahora'}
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
        </div>

        <div class="card stack">
          <h2 class="section-title">Respaldo de Datos (.json)</h2>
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
          <h2 class="section-title">Personalización del Taller</h2>
          <form id="settings-form" class="stack">
            <div class="grid-2">
              <div class="form-group">
                <label class="form-label" for="set-name">Nombre del taller</label>
                <input id="set-name" class="input" value="${escapeHtml(state.settings.workshopName)}" />
              </div>
              <div class="form-group">
                <label class="form-label" for="set-currency">Símbolo de moneda</label>
                <input id="set-currency" class="input" maxlength="4" value="${escapeHtml(state.settings.currency)}" />
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Guardar preferencias</button>
          </form>
        </div>

        <div class="card stack">
          <h2 class="section-title">Ayuda y Guía Rápida</h2>
          <p class="muted" style="margin:0;">
            Repasa en cualquier momento las funciones principales de TallerFix con el recorrido guiado de 6 pasos.
          </p>
          <button type="button" class="btn btn-outline-primary" id="open-tutorial-btn">🎓 Ver tutorial de ayuda</button>
        </div>

        <div class="card stack">
          <h2 class="section-title">Datos y Mantenimiento</h2>
          <div class="grid-2">
            <button type="button" class="btn btn-outline" id="load-demo-btn">🧪 Cargar ejemplo rápido</button>
            <button type="button" class="btn btn-outline-danger" id="clear-all-btn">🗑️ Borrar todos los datos</button>
          </div>
        </div>
      </div>
    `;

    const cloudUrlInput = document.getElementById('cloud-supabase-url');
    const cloudKeyInput = document.getElementById('cloud-supabase-key');
    const cloudTallerInput = document.getElementById('cloud-taller-id');
    const persistCloudInputs = () => {
      saveCloudConfig({
        ...cloudConfig,
        supabaseUrl: cloudUrlInput ? cloudUrlInput.value : cloudConfig.supabaseUrl,
        supabaseAnonKey: cloudKeyInput ? cloudKeyInput.value : cloudConfig.supabaseAnonKey,
        tallerId: cloudTallerInput ? cloudTallerInput.value : cloudConfig.tallerId
      });
    };
    if (cloudUrlInput) cloudUrlInput.addEventListener('input', persistCloudInputs);
    if (cloudKeyInput) cloudKeyInput.addEventListener('input', persistCloudInputs);
    if (cloudTallerInput) cloudTallerInput.addEventListener('input', persistCloudInputs);

    document.getElementById('cloud-sync-now-btn').addEventListener('click', () => {
      persistCloudInputs();
      syncWithSupabase({ manual: true });
    });

    document.getElementById('settings-form').addEventListener('submit', (e) => {
      e.preventDefault();
      state.settings.workshopName = document.getElementById('set-name').value.trim() || 'TallerFix';
      state.settings.currency = document.getElementById('set-currency').value.trim() || '$';
      saveState();
      showToast('Preferencias guardadas.', 'success');
      updateTopBar();
    });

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
                if (!validateCloudConfig(cloudConfig)) syncWithSupabase({ manual: false });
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
                if (!validateCloudConfig(cloudConfig)) syncWithSupabase({ manual: false });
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

    document.getElementById('open-tutorial-btn').addEventListener('click', () => {
      openOnboardingTutorial(0);
    });

    document.getElementById('load-demo-btn').addEventListener('click', () => {
      const now = Date.now();
      const samplePart = {
        id: now + 1,
        name: 'Módulo OLED',
        compatibleModel: 'Samsung A54',
        stockQuantity: 3,
        unitCost: 32000,
        updatedAtMillis: now
      };
      const sampleOrder = {
        id: now + 2,
        orderCode: generateOrderCode(state.orders.map((o) => o.orderCode)),
        createdAtMillis: now - 3600000,
        clientName: 'Lucía Fernández',
        clientPhone: '11 2753-7869',
        deviceModel: 'Samsung A54',
        reportedIssue: 'Pantalla astillada sin imagen',
        estimatedDeliveryMillis: now,
        estimatedBudget: 78000,
        internalPartCost: 32000,
        receptionCheck: { ...defaultReceptionCheck(), enciende: 'FUNCIONA', carga: 'FUNCIONA', pantalla: 'NO_FUNCIONA' },
        status: 'LISTO_PARA_ENTREGAR',
        repairNotes: 'Cambio de módulo completo y prueba de carga.',
        updatedAtMillis: now,
        unlockPinOrPassword: '2580',
        unlockPattern: [0, 1, 2, 4, 6],
        photoPaths: [],
        usedSparePartId: samplePart.id,
        usedSparePartName: samplePart.name,
        deliveredAtMillis: null,
        labels: [{ name: 'Urgente', colorOption: 'RED' }],
        paymentStatus: 'SENADO',
        advancePaymentAmount: 20000
      };
      state.spareParts.push(samplePart);
      state.orders.push(sampleOrder);
      saveState();
      scheduleSparePartSync(samplePart, false);
      scheduleOrderSync(sampleOrder, false);
      showToast('Ejemplo cargado.', 'success');
      ui.activeTab = 'orders';
      render();
    });

    document.getElementById('clear-all-btn').addEventListener('click', () => {
      openModal(
        'Borrar todos los datos',
        `<p>Se eliminarán todas las órdenes, repuestos y movimientos de caja guardados en este navegador.</p>
         <div class="grid-2" style="margin-top:16px;">
           <button type="button" class="btn btn-outline" id="clr-cancel">Cancelar</button>
           <button type="button" class="btn btn-danger" id="clr-confirm">Borrar todo</button>
         </div>`,
        () => {
          document.getElementById('clr-cancel').addEventListener('click', closeModal);
          document.getElementById('clr-confirm').addEventListener('click', () => {
            state = defaultState();
            saveState();
            closeModal();
            showToast('Datos borrados.');
            render();
          });
        }
      );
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

  // ==================== Onboarding Tutorial (5 Steps) ====================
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
    document.getElementById('modal-close-btn').addEventListener('click', closeModal);
    document.getElementById('modal-root').addEventListener('click', (e) => {
      if (e.target.id === 'modal-root') closeModal();
    });

    setupOnboardingInteractions();
    window.addEventListener('online', () => {
      updateNetworkIndicator();
      if (!validateCloudConfig(cloudConfig)) {
        syncWithSupabase({ manual: false });
      }
    });
    window.addEventListener('offline', updateNetworkIndicator);
    updateNetworkIndicator();
    registerServiceWorker();
    render();

    if (!validateCloudConfig(cloudConfig) && navigator.onLine !== false) {
      syncWithSupabase({ manual: false });
    }

    if (!isTutorialCompleted()) {
      openOnboardingTutorial(0);
    }
  });
})(typeof window !== 'undefined' ? window : globalThis);
