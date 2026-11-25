'use strict';

(() => {
    const SVG_NS = 'http://www.w3.org/2000/svg';

    const CATALOGO_ALIMENTOS = [
        { nombre: 'Pechuga de pollo (100g)', proteinasG: 31, carbohidratosG: 0, grasasG: 3.6 },
        { nombre: 'Huevos revueltos (2 pzas)', proteinasG: 12.6, carbohidratosG: 1.2, grasasG: 10 },
        { nombre: 'Arroz cocido (100g)', proteinasG: 2.7, carbohidratosG: 28, grasasG: 0.3 },
        { nombre: 'Avena natural (50g)', proteinasG: 6.8, carbohidratosG: 33, grasasG: 3.5 },
        { nombre: 'Salmón a la plancha (100g)', proteinasG: 22, carbohidratosG: 0, grasasG: 13 },
        { nombre: 'Yogur griego natural (150g)', proteinasG: 15, carbohidratosG: 6, grasasG: 3 },
        { nombre: 'Plátano mediano (1 pza)', proteinasG: 1.3, carbohidratosG: 27, grasasG: 0.4 },
        { nombre: 'Aguacate (1/2 pza)', proteinasG: 1.5, carbohidratosG: 6, grasasG: 11 },
        { nombre: 'Atún en agua (1 lata)', proteinasG: 24, carbohidratosG: 0, grasasG: 1 },
        { nombre: 'Pan integral (2 rebanadas)', proteinasG: 7, carbohidratosG: 26, grasasG: 2.2 },
        { nombre: 'Almendras (30g)', proteinasG: 6.3, carbohidratosG: 6.5, grasasG: 15 },
        { nombre: 'Batido de proteína (1 scoop)', proteinasG: 24, carbohidratosG: 3, grasasG: 1.5 }
    ];

    const estado = {
        csrfToken: '',
        nivelesActividad: [],
        tiposComida: [],
        sexo: 'MASCULINO',
        nivelActividad: 'MODERADO',
        ajusteObjetivo: 0,
        caloriasEditadasManual: false,
        porcionCatalogo: 1,
        tipoComidaActivo: 'DESAYUNO',
        filtroDiario: 'TODOS',
        tmbActual: null,
        tdeeActual: null,
        macrosActuales: null,
        registro: null,
        confirmarLimpiar: false
    };

    const el = {
        fechaActual: document.getElementById('fecha-actual'),
        notificacion: document.getElementById('notificacion'),
        badgeComidas: document.getElementById('badge-comidas'),
        tabs: document.querySelectorAll('.tab-btn'),
        vistas: document.querySelectorAll('.vista'),

        btnCargarEjemplo: document.getElementById('btn-cargar-ejemplo'),
        btnSexoM: document.getElementById('btn-sexo-m'),
        btnSexoF: document.getElementById('btn-sexo-f'),
        inputPeso: document.getElementById('input-peso'),
        inputAltura: document.getElementById('input-altura'),
        inputEdad: document.getElementById('input-edad'),
        errorTmb: document.getElementById('error-tmb'),

        gridActividad: document.getElementById('grid-actividad'),
        errorGasto: document.getElementById('error-gasto'),

        goalCards: document.querySelectorAll('.goal-card'),
        inputCaloriasMeta: document.getElementById('input-calorias-meta'),
        btnSyncTdee: document.getElementById('btn-sync-tdee'),
        presets: document.querySelectorAll('.presets-row .chip'),
        pctProt: document.getElementById('pct-prot'),
        pctCarb: document.getElementById('pct-carb'),
        pctFat: document.getElementById('pct-fat'),
        rangeProt: document.getElementById('range-prot'),
        rangeCarb: document.getElementById('range-carb'),
        rangeFat: document.getElementById('range-fat'),
        estadoSumaMacros: document.getElementById('estado-suma-macros'),
        btnAuto100: document.getElementById('btn-auto-100'),
        btnCalcularPlan: document.getElementById('btn-calcular-plan'),
        errorMacros: document.getElementById('error-macros'),

        resTmb: document.getElementById('res-tmb'),
        resTdee: document.getElementById('res-tdee'),
        resActividadTxt: document.getElementById('res-actividad-txt'),
        resMetaKcal: document.getElementById('res-meta-kcal'),
        donutMacrosHost: document.getElementById('donut-macros-host'),
        resProtG: document.getElementById('res-prot-g'),
        resProtMeta: document.getElementById('res-prot-meta'),
        resCarbG: document.getElementById('res-carb-g'),
        resCarbMeta: document.getElementById('res-carb-meta'),
        resFatG: document.getElementById('res-fat-g'),
        resFatMeta: document.getElementById('res-fat-meta'),
        resFormulaLive: document.getElementById('res-formula-live'),
        btnIrComidas: document.getElementById('btn-ir-comidas'),

        donutProgresoHost: document.getElementById('donut-progreso-host'),
        diaKcalConsumidas: document.getElementById('dia-kcal-consumidas'),
        diaKcalSub: document.getElementById('dia-kcal-sub'),
        diaEstadoTitulo: document.getElementById('dia-estado-titulo'),
        diaEstadoDesc: document.getElementById('dia-estado-desc'),
        diaProtTxt: document.getElementById('dia-prot-txt'),
        diaProtBar: document.getElementById('dia-prot-bar'),
        diaCarbTxt: document.getElementById('dia-carb-txt'),
        diaCarbBar: document.getElementById('dia-carb-bar'),
        diaFatTxt: document.getElementById('dia-fat-txt'),
        diaFatBar: document.getElementById('dia-fat-bar'),

        selectorTipoComida: document.getElementById('selector-tipo-comida'),
        buscarCatalogo: document.getElementById('buscar-catalogo'),
        gridCatalogo: document.getElementById('grid-catalogo'),
        porcionBtns: document.querySelectorAll('[data-porcion]'),

        formComidaCustom: document.getElementById('form-comida-custom'),
        customNombre: document.getElementById('custom-nombre'),
        customProt: document.getElementById('custom-prot'),
        customCarb: document.getElementById('custom-carb'),
        customFat: document.getElementById('custom-fat'),
        customAutoKcal: document.getElementById('custom-auto-kcal'),
        previewKcalCustom: document.getElementById('preview-kcal-custom'),
        wrapKcalManual: document.getElementById('wrap-kcal-manual'),
        customKcal: document.getElementById('custom-kcal'),
        errorComida: document.getElementById('error-comida'),

        subtituloDiario: document.getElementById('subtitulo-diario'),
        btnLimpiarDia: document.getElementById('btn-limpiar-dia'),
        filtrosDiario: document.getElementById('filtros-diario'),
        diarioVacio: document.getElementById('diario-vacio'),
        diarioLista: document.getElementById('diario-lista'),
        btnEjemploComidas: document.getElementById('btn-ejemplo-comidas')
    };

    let timerToast = null;
    let timerRecalculo = null;

    function toast(msg) {
        el.notificacion.textContent = msg;
        el.notificacion.classList.remove('oculto');
        if (timerToast !== null) {
            clearTimeout(timerToast);
        }
        timerToast = setTimeout(() => el.notificacion.classList.add('oculto'), 2800);
    }

    function setError(box, msg) {
        if (!msg) {
            box.textContent = '';
            box.classList.add('oculto');
            return;
        }
        box.textContent = msg;
        box.classList.remove('oculto');
    }

    function fmt(n, dec = 1) {
        return Number(n).toFixed(dec);
    }

    function cambiarVista(vistaId) {
        el.vistas.forEach((v) => v.classList.toggle('oculto', v.id !== vistaId));
        el.tabs.forEach((btn) => {
            const activa = btn.getAttribute('data-vista') === vistaId;
            btn.classList.toggle('active', activa);
            btn.setAttribute('aria-selected', activa ? 'true' : 'false');
        });
    }

    async function apiGet(ruta) {
        const res = await fetch(ruta, { method: 'GET', headers: { Accept: 'application/json' } });
        const data = await res.json();
        if (!res.ok) {
            throw new Error(data.error || 'Error de comunicación.');
        }
        return data;
    }

    async function apiPost(ruta, payload) {
        const res = await fetch(ruta, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Accept: 'application/json',
                'X-CSRF-Token': estado.csrfToken
            },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            throw new Error(data.error || 'Datos inválidos.');
        }
        return data;
    }

    /**
     * Dibuja un gráfico circular SVG usando createElementNS (sin innerHTML ni estilos inline).
     */
    function renderDonutSvg(host, segmentos) {
        host.replaceChildren();
        const size = 140;
        const radio = 54;
        const circunferencia = 2 * Math.PI * radio;

        const svg = document.createElementNS(SVG_NS, 'svg');
        svg.setAttribute('viewBox', `0 0 ${size} ${size}`);
        svg.setAttribute('width', '100%');
        svg.setAttribute('height', '100%');

        const fondo = document.createElementNS(SVG_NS, 'circle');
        fondo.setAttribute('cx', '70');
        fondo.setAttribute('cy', '70');
        fondo.setAttribute('r', String(radio));
        fondo.setAttribute('fill', 'none');
        fondo.setAttribute('stroke', '#e5ecea');
        fondo.setAttribute('stroke-width', '14');
        svg.appendChild(fondo);

        let acumulado = 0;
        segmentos.forEach((seg) => {
            const pct = Math.max(0, Math.min(100, seg.porcentaje));
            if (pct <= 0) {
                return;
            }
            const longitud = (pct / 100) * circunferencia;
            const circ = document.createElementNS(SVG_NS, 'circle');
            circ.setAttribute('cx', '70');
            circ.setAttribute('cy', '70');
            circ.setAttribute('r', String(radio));
            circ.setAttribute('fill', 'none');
            circ.setAttribute('stroke', seg.color);
            circ.setAttribute('stroke-width', '14');
            circ.setAttribute('stroke-dasharray', `${longitud} ${circunferencia - longitud}`);
            circ.setAttribute('stroke-dashoffset', String(-(acumulado / 100) * circunferencia));
            circ.setAttribute('transform', 'rotate(-90 70 70)');
            svg.appendChild(circ);
            acumulado += pct;
        });

        host.appendChild(svg);
    }

    function renderNivelesActividad() {
        el.gridActividad.replaceChildren();
        estado.nivelesActividad.forEach((n) => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'activity-tile' + (estado.nivelActividad === n.codigo ? ' active' : '');
            btn.setAttribute('role', 'radio');
            btn.setAttribute('aria-checked', estado.nivelActividad === n.codigo ? 'true' : 'false');

            const name = document.createElement('span');
            name.className = 'act-name';
            name.textContent = n.nombre;

            const factor = document.createElement('span');
            factor.className = 'act-factor';
            factor.textContent = `×${Number(n.factor).toFixed(3).replace(/0+$/, '').replace(/\.$/, '')}`;

            const desc = document.createElement('span');
            desc.className = 'act-desc';
            desc.textContent = n.descripcion;

            btn.appendChild(name);
            btn.appendChild(factor);
            btn.appendChild(desc);

            btn.addEventListener('click', () => {
                estado.nivelActividad = n.codigo;
                estado.caloriasEditadasManual = false;
                renderNivelesActividad();
                recalcularPlanCompleto(false);
            });

            el.gridActividad.appendChild(btn);
        });
    }

    function actualizarEstadoSuma() {
        const p = parseFloat(el.pctProt.value) || 0;
        const c = parseFloat(el.pctCarb.value) || 0;
        const f = parseFloat(el.pctFat.value) || 0;
        const suma = p + c + f;
        const diff = 100 - suma;
        const valida = Math.abs(diff) <= 1e-6;

        if (valida) {
            el.estadoSumaMacros.textContent = 'Suma: 100% — Listo';
        } else if (diff > 0) {
            el.estadoSumaMacros.textContent = `Suma: ${fmt(suma, 1)}% (faltan ${fmt(diff, 1)}%)`;
        } else {
            el.estadoSumaMacros.textContent = `Suma: ${fmt(suma, 1)}% (sobran ${fmt(Math.abs(diff), 1)}%)`;
        }

        el.estadoSumaMacros.classList.toggle('sum-ok', valida);
        el.estadoSumaMacros.classList.toggle('sum-bad', !valida);
        el.btnAuto100.classList.toggle('oculto', valida);
        return valida;
    }

    function programarRecalculo() {
        if (timerRecalculo !== null) {
            clearTimeout(timerRecalculo);
        }
        timerRecalculo = setTimeout(() => recalcularPlanCompleto(false), 180);
    }

    async function recalcularPlanCompleto(notificar) {
        setError(el.errorTmb, '');
        setError(el.errorGasto, '');
        setError(el.errorMacros, '');

        const peso = parseFloat(el.inputPeso.value);
        const altura = parseFloat(el.inputAltura.value);
        const edad = parseInt(el.inputEdad.value, 10);

        // 1. TMB
        let tmbRes;
        try {
            tmbRes = await apiPost('/api/tmb', {
                pesoKg: peso,
                alturaCm: altura,
                edadAnios: edad,
                sexo: estado.sexo
            });
            estado.tmbActual = tmbRes.tmb;
            el.resTmb.textContent = fmt(tmbRes.tmb, 0);
        } catch (err) {
            setError(el.errorTmb, err.message);
            return;
        }

        // 2. Gasto calórico diario
        let gastoRes;
        try {
            gastoRes = await apiPost('/api/gasto-calorico', {
                tmb: tmbRes.tmb,
                nivelActividad: estado.nivelActividad
            });
            estado.tdeeActual = gastoRes.gastoCalorico;
            el.resTdee.textContent = fmt(gastoRes.gastoCalorico, 0);
            el.resActividadTxt.textContent = `${gastoRes.nivelNombre} (×${gastoRes.factor})`;

            if (!estado.caloriasEditadasManual) {
                const sugeridas = Math.max(800, Math.round(gastoRes.gastoCalorico + estado.ajusteObjetivo));
                el.inputCaloriasMeta.value = String(sugeridas);
            }
        } catch (err) {
            setError(el.errorGasto, err.message);
            return;
        }

        const signoSexo = estado.sexo === 'MASCULINO' ? '+ 5' : '− 161';
        el.resFormulaLive.textContent =
            `Cálculo aplicado: (10×${peso}) + (6.25×${altura}) − (5×${edad}) ${signoSexo} = ${fmt(tmbRes.tmb, 1)} kcal → ×${gastoRes.factor} = ${fmt(gastoRes.gastoCalorico, 1)} kcal/día.`;

        // 3. Macronutrientes
        try {
            const macrosRes = await apiPost('/api/macros', {
                caloriasTotales: parseFloat(el.inputCaloriasMeta.value),
                porcentajeProteinas: parseFloat(el.pctProt.value),
                porcentajeCarbohidratos: parseFloat(el.pctCarb.value),
                porcentajeGrasas: parseFloat(el.pctFat.value)
            });

            estado.macrosActuales = macrosRes;
            el.resMetaKcal.textContent = fmt(macrosRes.caloriasTotales, 0);
            el.resProtG.textContent = `${fmt(macrosRes.gramosProteinas, 0)} g`;
            el.resProtMeta.textContent = `${fmt(macrosRes.caloriasProteinas, 0)} kcal · ${fmt(macrosRes.porcentajeProteinas, 0)}%`;
            el.resCarbG.textContent = `${fmt(macrosRes.gramosCarbohidratos, 0)} g`;
            el.resCarbMeta.textContent = `${fmt(macrosRes.caloriasCarbohidratos, 0)} kcal · ${fmt(macrosRes.porcentajeCarbohidratos, 0)}%`;
            el.resFatG.textContent = `${fmt(macrosRes.gramosGrasas, 0)} g`;
            el.resFatMeta.textContent = `${fmt(macrosRes.caloriasGrasas, 0)} kcal · ${fmt(macrosRes.porcentajeGrasas, 0)}%`;

            renderDonutSvg(el.donutMacrosHost, [
                { porcentaje: macrosRes.porcentajeProteinas, color: '#2563eb' },
                { porcentaje: macrosRes.porcentajeCarbohidratos, color: '#d97706' },
                { porcentaje: macrosRes.porcentajeGrasas, color: '#9333ea' }
            ]);

            const registro = await apiGet('/api/comidas');
            renderRegistro(registro);

            if (notificar) {
                toast('Plan nutricional actualizado y aplicado a tu diario.');
            }
        } catch (err) {
            setError(el.errorMacros, err.message);
        }
    }

    function renderSelectoresComida() {
        el.selectorTipoComida.replaceChildren();
        estado.tiposComida.forEach((t) => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'chip' + (estado.tipoComidaActivo === t.codigo ? ' active' : '');
            btn.textContent = t.etiqueta;
            btn.addEventListener('click', () => {
                estado.tipoComidaActivo = t.codigo;
                renderSelectoresComida();
            });
            el.selectorTipoComida.appendChild(btn);
        });

        el.filtrosDiario.replaceChildren();
        const filtros = [{ codigo: 'TODOS', etiqueta: 'Todas' }, ...estado.tiposComida];
        filtros.forEach((f) => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'chip chip-xs' + (estado.filtroDiario === f.codigo ? ' active' : '');
            btn.textContent = f.etiqueta;
            btn.addEventListener('click', () => {
                estado.filtroDiario = f.codigo;
                renderSelectoresComida();
                if (estado.registro) {
                    renderRegistro(estado.registro);
                }
            });
            el.filtrosDiario.appendChild(btn);
        });
    }

    function renderCatalogo() {
        const filtro = (el.buscarCatalogo.value || '').trim().toLowerCase();
        const mult = estado.porcionCatalogo;
        el.gridCatalogo.replaceChildren();

        const visibles = CATALOGO_ALIMENTOS.filter((a) => a.nombre.toLowerCase().includes(filtro));
        if (visibles.length === 0) {
            const aviso = document.createElement('p');
            aviso.className = 'muted';
            aviso.textContent = 'Sin coincidencias. Puedes agregarlo abajo como alimento personalizado.';
            el.gridCatalogo.appendChild(aviso);
            return;
        }

        visibles.forEach((item) => {
            const p = item.proteinasG * mult;
            const c = item.carbohidratosG * mult;
            const f = item.grasasG * mult;
            const kcal = p * 4 + c * 4 + f * 9;

            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'food-pill';

            const top = document.createElement('div');
            top.className = 'food-pill-top';

            const nombre = document.createElement('span');
            nombre.textContent = mult === 1 ? item.nombre : `${item.nombre} ×${mult}`;

            const kcalEl = document.createElement('span');
            kcalEl.className = 'food-pill-kcal';
            kcalEl.textContent = `${fmt(kcal, 0)} kcal`;

            const macros = document.createElement('span');
            macros.className = 'food-pill-macros';
            macros.textContent = `P ${fmt(p, 1)}g · C ${fmt(c, 1)}g · G ${fmt(f, 1)}g`;

            top.appendChild(nombre);
            top.appendChild(kcalEl);
            btn.appendChild(top);
            btn.appendChild(macros);

            btn.addEventListener('click', () => {
                agregarAlimentoServidor({
                    tipoComida: estado.tipoComidaActivo,
                    nombre: mult === 1 ? item.nombre : `${item.nombre} (×${mult})`,
                    proteinasG: Number(p.toFixed(1)),
                    carbohidratosG: Number(c.toFixed(1)),
                    grasasG: Number(f.toFixed(1)),
                    calcularCaloriasAuto: true
                });
            });

            el.gridCatalogo.appendChild(btn);
        });
    }

    async function agregarAlimentoServidor(payload) {
        setError(el.errorComida, '');
        try {
            const actualizado = await apiPost('/api/comidas/agregar', payload);
            renderRegistro(actualizado);
            toast(`Agregado: ${payload.nombre}`);
        } catch (err) {
            setError(el.errorComida, err.message);
        }
    }

    function actualizarPreviewCustom() {
        const p = parseFloat(el.customProt.value) || 0;
        const c = parseFloat(el.customCarb.value) || 0;
        const f = parseFloat(el.customFat.value) || 0;
        const kcal = Math.max(0, p * 4 + c * 4 + f * 9);
        el.previewKcalCustom.textContent = `Estimado: ${fmt(kcal, 0)} kcal`;
    }

    function renderRegistro(registro) {
        estado.registro = registro;
        el.fechaActual.textContent = `Día ${registro.fecha}`;
        el.badgeComidas.textContent = String(registro.cantidadAlimentos);
        el.subtituloDiario.textContent = `${registro.cantidadAlimentos} ${registro.cantidadAlimentos === 1 ? 'alimento registrado' : 'alimentos registrados'} · ${fmt(registro.totalCalorias, 0)} kcal`;

        el.diaKcalConsumidas.textContent = fmt(registro.totalCalorias, 0);

        if (registro.meta && registro.balance) {
            const metaKcal = registro.meta.caloriasTotales;
            const pctKcal = metaKcal > 0 ? Math.min(100, (registro.totalCalorias / metaKcal) * 100) : 0;
            const exceso = registro.balance.caloriasRestantes < 0;

            el.diaKcalSub.textContent = `de ${fmt(metaKcal, 0)} kcal`;
            renderDonutSvg(el.donutProgresoHost, [
                { porcentaje: pctKcal, color: exceso ? '#b91c1c' : '#0f766e' }
            ]);

            if (registro.vacio) {
                el.diaEstadoTitulo.textContent = `Tu meta de hoy es ${fmt(metaKcal, 0)} kcal`;
                el.diaEstadoDesc.textContent = 'Agrega tu primer alimento para comenzar el seguimiento.';
            } else if (!exceso) {
                el.diaEstadoTitulo.textContent = `Te faltan ${fmt(registro.balance.caloriasRestantes, 0)} kcal para tu meta`;
                el.diaEstadoDesc.textContent = `Llevas ${fmt(pctKcal, 0)}% de tus calorías diarias completadas.`;
            } else {
                el.diaEstadoTitulo.textContent = `Superaste tu meta por ${fmt(Math.abs(registro.balance.caloriasRestantes), 0)} kcal`;
                el.diaEstadoDesc.textContent = 'Puedes revisar las porciones o ajustar tu objetivo en Mi Plan.';
            }

            actualizarBarra(el.diaProtTxt, el.diaProtBar, registro.totalProteinasG, registro.meta.gramosProteinas);
            actualizarBarra(el.diaCarbTxt, el.diaCarbBar, registro.totalCarbohidratosG, registro.meta.gramosCarbohidratos);
            actualizarBarra(el.diaFatTxt, el.diaFatBar, registro.totalGrasasG, registro.meta.gramosGrasas);
        } else {
            el.diaKcalSub.textContent = 'kcal hoy';
            renderDonutSvg(el.donutProgresoHost, [{ porcentaje: registro.vacio ? 0 : 100, color: '#0f766e' }]);
            el.diaEstadoTitulo.textContent = registro.vacio
                ? 'Empieza registrando tu primera comida'
                : `Has registrado ${fmt(registro.totalCalorias, 0)} kcal hoy`;
            el.diaEstadoDesc.textContent = 'Configura tu plan en "Mi Plan" para ver tu progreso contra una meta.';
            el.diaProtTxt.textContent = `${fmt(registro.totalProteinasG, 1)} g`;
            el.diaCarbTxt.textContent = `${fmt(registro.totalCarbohidratosG, 1)} g`;
            el.diaFatTxt.textContent = `${fmt(registro.totalGrasasG, 1)} g`;
            el.diaProtBar.value = 0;
            el.diaCarbBar.value = 0;
            el.diaFatBar.value = 0;
        }

        const entradas = estado.filtroDiario === 'TODOS'
            ? registro.entradas
            : registro.entradas.filter((e) => e.tipoComida === estado.filtroDiario);

        if (registro.vacio || entradas.length === 0) {
            el.diarioVacio.classList.remove('oculto');
            el.diarioLista.classList.add('oculto');
            const titulo = el.diarioVacio.querySelector('.empty-title');
            if (titulo) {
                titulo.textContent = registro.vacio
                    ? 'Tu diario de hoy está vacío'
                    : 'No hay alimentos en esta comida';
            }
            el.diarioLista.replaceChildren();
            return;
        }

        el.diarioVacio.classList.add('oculto');
        el.diarioLista.classList.remove('oculto');
        el.diarioLista.replaceChildren();

        // Agrupar entradas por tipo de comida en el orden de TipoComida
        estado.tiposComida.forEach((tipo) => {
            const grupo = entradas.filter((e) => e.tipoComida === tipo.codigo);
            if (grupo.length === 0) {
                return;
            }
            const subtotalKcal = grupo.reduce((acc, item) => acc + item.calorias, 0);

            const cardGrupo = document.createElement('div');
            cardGrupo.className = 'meal-group';

            const head = document.createElement('div');
            head.className = 'meal-group-head';
            const tituloGrupo = document.createElement('span');
            tituloGrupo.textContent = `${tipo.etiqueta} (${grupo.length})`;
            const kcalGrupo = document.createElement('span');
            kcalGrupo.className = 'meal-group-kcal';
            kcalGrupo.textContent = `${fmt(subtotalKcal, 0)} kcal`;
            head.appendChild(tituloGrupo);
            head.appendChild(kcalGrupo);
            cardGrupo.appendChild(head);

            grupo.forEach((item) => {
                const fila = document.createElement('div');
                fila.className = 'meal-item';

                const info = document.createElement('div');
                info.className = 'meal-item-info';
                const nombre = document.createElement('span');
                nombre.className = 'meal-item-name';
                nombre.textContent = item.nombre;
                const meta = document.createElement('span');
                meta.className = 'meal-item-meta';
                meta.textContent = `P ${fmt(item.proteinasG, 1)}g · C ${fmt(item.carbohidratosG, 1)}g · G ${fmt(item.grasasG, 1)}g`;
                info.appendChild(nombre);
                info.appendChild(meta);

                const right = document.createElement('div');
                right.className = 'meal-item-right';
                const kcal = document.createElement('span');
                kcal.className = 'meal-item-kcal';
                kcal.textContent = `${fmt(item.calorias, 0)} kcal`;

                const btnDel = document.createElement('button');
                btnDel.type = 'button';
                btnDel.className = 'btn-icon-del';
                btnDel.textContent = 'Quitar';
                btnDel.addEventListener('click', async () => {
                    try {
                        const res = await apiPost('/api/comidas/eliminar', { indice: item.indice });
                        renderRegistro(res);
                        toast('Alimento eliminado.');
                    } catch (err) {
                        setError(el.errorComida, err.message);
                    }
                });

                right.appendChild(kcal);
                right.appendChild(btnDel);
                fila.appendChild(info);
                fila.appendChild(right);
                cardGrupo.appendChild(fila);
            });

            el.diarioLista.appendChild(cardGrupo);
        });
    }

    function actualizarBarra(txtEl, barEl, actual, meta) {
        txtEl.textContent = `${fmt(actual, 1)} / ${fmt(meta, 0)} g`;
        barEl.value = meta > 0 ? Math.min(100, Math.max(0, (actual / meta) * 100)) : 0;
    }

    function sincronizarSliders(origen, destino) {
        destino.value = origen.value;
        el.presets.forEach((p) => p.classList.remove('active'));
        if (actualizarEstadoSuma()) {
            programarRecalculo();
        }
    }

    // ==================== EVENTOS ====================
    el.tabs.forEach((btn) => {
        btn.addEventListener('click', () => cambiarVista(btn.getAttribute('data-vista')));
    });

    el.btnIrComidas.addEventListener('click', () => cambiarVista('vista-comidas'));

    [el.btnSexoM, el.btnSexoF].forEach((btn) => {
        btn.addEventListener('click', () => {
            estado.sexo = btn.getAttribute('data-sexo');
            el.btnSexoM.classList.toggle('active', estado.sexo === 'MASCULINO');
            el.btnSexoF.classList.toggle('active', estado.sexo === 'FEMENINO');
            estado.caloriasEditadasManual = false;
            recalcularPlanCompleto(false);
        });
    });

    [el.inputPeso, el.inputAltura, el.inputEdad].forEach((inp) => {
        inp.addEventListener('input', () => {
            estado.caloriasEditadasManual = false;
            programarRecalculo();
        });
    });

    el.goalCards.forEach((card) => {
        card.addEventListener('click', () => {
            estado.ajusteObjetivo = parseInt(card.getAttribute('data-ajuste'), 10);
            estado.caloriasEditadasManual = false;
            el.goalCards.forEach((c) => c.classList.toggle('active', c === card));
            recalcularPlanCompleto(false);
        });
    });

    el.inputCaloriasMeta.addEventListener('input', () => {
        estado.caloriasEditadasManual = true;
        programarRecalculo();
    });

    el.btnSyncTdee.addEventListener('click', () => {
        estado.caloriasEditadasManual = false;
        recalcularPlanCompleto(true);
    });

    el.presets.forEach((btn) => {
        btn.addEventListener('click', () => {
            const [p, c, f] = btn.getAttribute('data-preset').split(',');
            el.pctProt.value = p;
            el.rangeProt.value = p;
            el.pctCarb.value = c;
            el.rangeCarb.value = c;
            el.pctFat.value = f;
            el.rangeFat.value = f;
            el.presets.forEach((b) => b.classList.toggle('active', b === btn));
            actualizarEstadoSuma();
            recalcularPlanCompleto(false);
        });
    });

    el.pctProt.addEventListener('input', () => sincronizarSliders(el.pctProt, el.rangeProt));
    el.rangeProt.addEventListener('input', () => sincronizarSliders(el.rangeProt, el.pctProt));
    el.pctCarb.addEventListener('input', () => sincronizarSliders(el.pctCarb, el.rangeCarb));
    el.rangeCarb.addEventListener('input', () => sincronizarSliders(el.rangeCarb, el.pctCarb));
    el.pctFat.addEventListener('input', () => sincronizarSliders(el.pctFat, el.rangeFat));
    el.rangeFat.addEventListener('input', () => sincronizarSliders(el.rangeFat, el.pctFat));

    el.btnAuto100.addEventListener('click', () => {
        const p = Math.max(0, Math.min(100, parseFloat(el.pctProt.value) || 0));
        const f = Math.max(0, Math.min(100 - p, parseFloat(el.pctFat.value) || 0));
        const c = Math.max(0, 100 - p - f);
        el.pctProt.value = String(Math.round(p));
        el.rangeProt.value = el.pctProt.value;
        el.pctCarb.value = String(Math.round(c));
        el.rangeCarb.value = el.pctCarb.value;
        el.pctFat.value = String(Math.round(f));
        el.rangeFat.value = el.pctFat.value;
        actualizarEstadoSuma();
        recalcularPlanCompleto(true);
    });

    el.btnCalcularPlan.addEventListener('click', () => recalcularPlanCompleto(true));

    el.btnCargarEjemplo.addEventListener('click', () => {
        estado.sexo = 'FEMENINO';
        el.btnSexoM.classList.remove('active');
        el.btnSexoF.classList.add('active');
        el.inputPeso.value = '62';
        el.inputAltura.value = '166';
        el.inputEdad.value = '26';
        estado.nivelActividad = 'MODERADO';
        estado.ajusteObjetivo = 0;
        estado.caloriasEditadasManual = false;
        el.goalCards.forEach((c) => c.classList.toggle('active', c.getAttribute('data-ajuste') === '0'));
        renderNivelesActividad();
        recalcularPlanCompleto(true);
    });

    el.buscarCatalogo.addEventListener('input', renderCatalogo);

    el.porcionBtns.forEach((btn) => {
        btn.addEventListener('click', () => {
            estado.porcionCatalogo = parseFloat(btn.getAttribute('data-porcion'));
            el.porcionBtns.forEach((b) => b.classList.toggle('active', b === btn));
            renderCatalogo();
        });
    });

    [el.customProt, el.customCarb, el.customFat].forEach((i) => i.addEventListener('input', actualizarPreviewCustom));

    el.customAutoKcal.addEventListener('change', () => {
        el.wrapKcalManual.classList.toggle('oculto', el.customAutoKcal.checked);
    });

    el.formComidaCustom.addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const auto = el.customAutoKcal.checked;
        const payload = {
            tipoComida: estado.tipoComidaActivo,
            nombre: el.customNombre.value,
            proteinasG: parseFloat(el.customProt.value),
            carbohidratosG: parseFloat(el.customCarb.value),
            grasasG: parseFloat(el.customFat.value),
            calcularCaloriasAuto: auto
        };
        if (!auto) {
            payload.calorias = parseFloat(el.customKcal.value);
        }
        await agregarAlimentoServidor(payload);
        if (el.errorComida.classList.contains('oculto')) {
            el.customNombre.value = '';
            el.customProt.value = '0';
            el.customCarb.value = '0';
            el.customFat.value = '0';
            el.customKcal.value = '0';
            actualizarPreviewCustom();
        }
    });

    el.btnLimpiarDia.addEventListener('click', async () => {
        if (!estado.registro || estado.registro.vacio) {
            toast('El diario ya está vacío.');
            return;
        }
        if (!estado.confirmarLimpiar) {
            estado.confirmarLimpiar = true;
            el.btnLimpiarDia.textContent = '¿Confirmar limpiar?';
            setTimeout(() => {
                estado.confirmarLimpiar = false;
                el.btnLimpiarDia.textContent = 'Limpiar día';
            }, 4000);
            return;
        }
        estado.confirmarLimpiar = false;
        el.btnLimpiarDia.textContent = 'Limpiar día';
        try {
            const res = await apiPost('/api/comidas/limpiar', {});
            renderRegistro(res);
            toast('Diario limpiado.');
        } catch (err) {
            setError(el.errorComida, err.message);
        }
    });

    el.btnEjemploComidas.addEventListener('click', async () => {
        const ejemplos = [
            { tipoComida: 'DESAYUNO', nombre: 'Avena con yogur griego', proteinasG: 22, carbohidratosG: 39, grasasG: 6.5, calcularCaloriasAuto: true },
            { tipoComida: 'ALMUERZO', nombre: 'Pechuga de pollo con arroz', proteinasG: 34, carbohidratosG: 42, grasasG: 4, calcularCaloriasAuto: true },
            { tipoComida: 'SNACK', nombre: 'Plátano con almendras', proteinasG: 7.5, carbohidratosG: 33.5, grasasG: 15.4, calcularCaloriasAuto: true }
        ];
        for (const item of ejemplos) {
            await apiPost('/api/comidas/agregar', item);
        }
        const registro = await apiGet('/api/comidas');
        renderRegistro(registro);
        toast('Menú de ejemplo agregado.');
    });

    // ==================== INICIO ====================
    async function inicializar() {
        try {
            const config = await apiGet('/api/config');
            estado.csrfToken = config.csrfToken;
            estado.nivelesActividad = config.nivelesActividad;
            estado.tiposComida = config.tiposComida;

            renderNivelesActividad();
            renderSelectoresComida();
            renderCatalogo();
            actualizarEstadoSuma();
            actualizarPreviewCustom();

            await recalcularPlanCompleto(false);
        } catch (err) {
            setError(el.errorTmb, 'No se pudo conectar con el servidor local.');
        }
    }

    inicializar();
})();
