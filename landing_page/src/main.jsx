import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const iconPaths = {
  wallet: (
    <>
      <path d="M4 7.5h15a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a3 3 0 0 1-3-3v-12a2 2 0 0 1 2-2h14" />
      <path d="M21 12h-5a2 2 0 0 0 0 4h5" />
      <path d="M16 14h.01" />
    </>
  ),
  arrow: <path d="M5 12h14m-7-7 7 7-7 7" />,
  chart: (
    <>
      <path d="M3 3v18h18" />
      <path d="m19 9-5 5-4-4-5 5" />
    </>
  ),
  sliders: (
    <>
      <path d="M4 21v-7m0-4V3m8 18v-9m0-4V3m8 18v-5m0-4V3" />
      <path d="M2 14h4m4-6h4m4 8h4" />
    </>
  ),
  categories: (
    <>
      <rect x="3" y="3" width="8" height="8" rx="2" />
      <rect x="13" y="3" width="8" height="5" rx="2" />
      <rect x="13" y="10" width="8" height="11" rx="2" />
      <rect x="3" y="13" width="8" height="8" rx="2" />
    </>
  ),
  shield: (
    <>
      <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11Z" />
      <path d="m9 12 2 2 4-4" />
    </>
  ),
  check: <path d="m5 12 4 4L19 6" />,
  lock: (
    <>
      <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
      <path d="M7 11V7a5 5 0 0 1 10 0v4" />
    </>
  ),
  eye: (
    <>
      <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
      <circle cx="12" cy="12" r="3" />
    </>
  ),
  users: (
    <>
      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
    </>
  ),
  menu: (
    <>
      <path d="M4 6h16M4 12h16M4 18h16" />
    </>
  ),
  close: <path d="m18 6-12 12M6 6l12 12" />,
  spark: (
    <>
      <path d="m12 3 1.9 5.8L20 11l-6.1 2.2L12 19l-1.9-5.8L4 11l6.1-2.2L12 3Z" />
      <path d="m19 14 1 2.5 2.5 1-2.5 1-1 2.5-1-2.5-2.5-1 2.5-1 1-2.5Z" />
    </>
  ),
};

function Icon({ name, size = 20, className = '' }) {
  return (
    <svg
      aria-hidden="true"
      className={className}
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {iconPaths[name]}
    </svg>
  );
}

function Brand({ light = false }) {
  return (
    <a className={`brand${light ? ' brand-light' : ''}`} href="/" aria-label="MisGastos, inicio">
      <span className="brand-mark"><Icon name="wallet" size={21} /></span>
      <span>MisGastos</span>
    </a>
  );
}

function DashboardPreview() {
  const bars = [42, 63, 48, 77, 57, 91, 68, 84, 55, 74, 96, 70];

  return (
    <div className="preview-wrap" aria-label="Vista de ejemplo del panel de MisGastos">
      <div className="preview-orbit orbit-one" />
      <div className="preview-orbit orbit-two" />
      <div className="dashboard-preview">
        <div className="preview-sidebar">
          <div className="preview-mini-brand"><span className="mini-brand-mark"><Icon name="wallet" size={15} /></span><span>MisGastos</span></div>
          <div className="preview-nav active"><span className="preview-nav-dot" />Resumen</div>
          <div className="preview-nav"><span className="preview-nav-dot" />Movimientos</div>
          <div className="preview-nav"><span className="preview-nav-dot" />Presupuestos</div>
          <div className="preview-nav"><span className="preview-nav-dot" />Categorías</div>
          <div className="preview-sidebar-bottom"><span className="preview-avatar">MG</span><span>Mi espacio</span></div>
        </div>
        <div className="preview-content">
          <div className="preview-topline">
            <div><span className="preview-eyebrow">RESUMEN MENSUAL</span><div className="preview-month">Octubre 2025</div></div>
            <span className="preview-period">Este mes <span>⌄</span></span>
          </div>
          <div className="preview-metrics">
            <div className="preview-metric"><span>Ingresos</span><strong className="metric-income">2.850 €</strong><small><i /> Este mes</small></div>
            <div className="preview-metric"><span>Gastos</span><strong>1.246 €</strong><small>En 5 categorías</small></div>
            <div className="preview-metric"><span>Balance</span><strong className="metric-balance">+1.604 €</strong><small><i /> Disponible</small></div>
          </div>
          <div className="preview-chart-card">
            <div className="preview-chart-heading"><div><strong>Ingresos y gastos</strong><span>Últimos 6 meses</span></div><span className="chart-legend"><i /> Ingresos <i className="legend-expense" /> Gastos</span></div>
            <div className="preview-chart">
              <div className="chart-y-labels"><span>3k</span><span>2k</span><span>1k</span><span>0</span></div>
              <div className="chart-plot">
                <div className="chart-gridline line-one" /><div className="chart-gridline line-two" /><div className="chart-gridline line-three" />
                <div className="chart-bars">{bars.map((height, index) => <div className="chart-month" key={index}><i style={{ height: `${height}%` }} /><i style={{ height: `${Math.max(24, height - 31)}%` }} /></div>)}</div>
              </div>
            </div>
            <div className="chart-month-labels"><span>May</span><span>Jun</span><span>Jul</span><span>Ago</span><span>Sep</span><span>Oct</span></div>
          </div>
          <div className="preview-bottom-row">
            <div className="preview-budget">
              <div className="preview-small-heading"><strong>Presupuesto mensual</strong><span>Ver todo <Icon name="arrow" size={12} /></span></div>
              <div className="budget-line"><span className="budget-color food" /><span>Alimentación</span><strong>320 €</strong></div>
              <div className="budget-progress"><i style={{ width: '64%' }} /></div>
              <div className="budget-line"><span className="budget-color home" /><span>Hogar</span><strong>580 €</strong></div>
              <div className="budget-progress"><i className="progress-home" style={{ width: '78%' }} /></div>
            </div>
            <div className="preview-balance">
              <span className="balance-icon"><Icon name="chart" size={17} /></span>
              <span>Balance disponible</span>
              <strong>1.604 €</strong>
              <small>Ingresos menos gastos</small>
            </div>
          </div>
        </div>
      </div>
      <div className="floating-note"><span className="floating-check"><Icon name="check" size={15} /></span><span><strong>Todo en orden</strong><small>Presupuestos bajo control</small></span></div>
    </div>
  );
}

const features = [
  {
    icon: 'sliders',
    title: 'Control de gastos',
    description: 'Registra ingresos y gastos, organízalos por categoría y encuentra cada movimiento cuando lo necesites.',
    className: 'feature-wide',
    detail: 'Movimientos claros, sin hojas de cálculo',
    visual: true,
  },
  {
    icon: 'categories',
    title: 'Presupuestos por categoría',
    description: 'Define límites mensuales y recibe avisos cuando te acerques o superes el presupuesto.',
    className: 'feature-budget',
    detail: 'Seguimiento mensual',
  },
  {
    icon: 'chart',
    title: 'Una visión que ayuda a decidir',
    description: 'Consulta tu balance, compara los últimos meses y descubre en qué categorías se concentra tu gasto.',
    className: 'feature-analysis',
    detail: 'Ingresos · gastos · balance',
  },
];

function FeatureCard({ feature }) {
  return (
    <article className={`feature-card ${feature.className}`}>
      <div className="feature-icon"><Icon name={feature.icon} size={22} /></div>
      <h3>{feature.title}</h3>
      <p>{feature.description}</p>
      {feature.visual ? (
        <div className="transaction-preview" aria-hidden="true">
          <div className="transaction-head"><span>Movimiento</span><span>Categoría</span><span>Importe</span></div>
          <div className="transaction-row"><span><i className="transaction-icon coffee">C</i>Café del día</span><span>Alimentación</span><strong>− 3,50 €</strong></div>
          <div className="transaction-row"><span><i className="transaction-icon home">H</i>Alquiler</span><span>Hogar</span><strong>− 680,00 €</strong></div>
        </div>
      ) : (
        <div className={`feature-detail ${feature.className === 'feature-budget' ? 'detail-budget' : 'detail-analysis'}`}>
          <div className="detail-caption"><span>{feature.detail}</span><Icon name="arrow" size={15} /></div>
          {feature.className === 'feature-budget' ? (
            <><div className="detail-budget-label"><span>Alimentación</span><strong>64 %</strong></div><div className="progress-track"><span /></div><div className="detail-budget-label second-budget"><span>Transporte</span><strong>42 %</strong></div><div className="progress-track muted-track"><span /></div></>
          ) : (
            <div className="detail-stats"><div><small>Ingresos</small><strong>+2.850 €</strong></div><div><small>Gastos</small><strong>−1.246 €</strong></div></div>
          )}
        </div>
      )}
    </article>
  );
}

function App() {
  const [menuOpen, setMenuOpen] = useState(false);

  const closeMenu = () => setMenuOpen(false);

  return (
    <>
      <header className="site-header">
        <div className="header-inner">
          <Brand />
          <button
            className="menu-toggle"
            type="button"
            aria-label={menuOpen ? 'Cerrar menú' : 'Abrir menú'}
            aria-expanded={menuOpen}
            aria-controls="primary-navigation"
            onClick={() => setMenuOpen(!menuOpen)}
          >
            <Icon name={menuOpen ? 'close' : 'menu'} size={22} />
          </button>
          <nav id="primary-navigation" className={`primary-navigation${menuOpen ? ' navigation-open' : ''}`}>
            <a href="#funcionalidades" onClick={closeMenu}>Características</a>
            <a href="#analisis" onClick={closeMenu}>Análisis</a>
            <a href="#seguridad" onClick={closeMenu}>Seguridad</a>
            <a className="mobile-nav-cta" href="/app" onClick={closeMenu}>Comienza gratis <Icon name="arrow" size={16} /></a>
          </nav>
          <a className="button button-primary header-cta" href="/login">Iniciar sesión</a>
        </div>
      </header>

      <main>
        <section className="hero">
          <div className="hero-visual-bg" aria-hidden="true">
            <DashboardPreview />
          </div>
          <div className="hero-dark-overlay" aria-hidden="true" />
          <div className="hero-centered">
            <h1>Domina tus finanzas con <span>precisión absoluta.</span></h1>
            <p className="hero-description">La plataforma de gestión de gastos diseñada para profesionales que exigen control total, análisis avanzado y seguridad de nivel bancario. Despídete de las hojas de cálculo.</p>
            <div className="hero-actions">
              <a className="button button-hero-outline button-large" href="/login">Comienza gratis hoy <Icon name="arrow" size={18} /></a>
            </div>
          </div>
          <div className="hero-bottom hero-bottom-dark">
            <span>Una forma sencilla de cuidar tus finanzas personales</span>
            <div className="hero-bottom-items"><span><i className="bottom-dot teal-dot" />Organiza</span><span><i className="bottom-dot blue-dot" />Comprende</span><span><i className="bottom-dot green-dot" />Planifica</span></div>
          </div>
        </section>

        <section className="features-section section-shell" id="funcionalidades">
          <div className="section-heading">
            <div>
              <span className="section-kicker">INTELIGENCIA FINANCIERA</span>
              <h2>Inteligencia Financiera <span>Estructurada</span></h2>
            </div>
            <p>Herramientas precisas diseñadas para ofrecerte una visión clara y accionable de tu panorama económico.</p>
          </div>
          <div className="features-grid">
            {features.map((feature) => <FeatureCard feature={feature} key={feature.title} />)}
          </div>
        </section>

        <section className="analysis-section" id="analisis">
          <div className="analysis-inner section-shell">
            <div className="analysis-copy">
              <span className="section-kicker">UNA PERSPECTIVA MÁS AMPLIA</span>
              <h2>Entiende el presente. Planifica lo que viene.</h2>
              <p>El resumen mensual reúne tus ingresos, gastos y balance. Las gráficas te ayudan a comparar meses y ver cómo se distribuye el gasto.</p>
            </div>
            <div className="analysis-card">
              <div className="analysis-card-top"><div><span className="analysis-label">VISTA DE EJEMPLO</span><h3>Tu mes, de un vistazo</h3></div><span className="analysis-period">Resumen</span></div>
              <div className="analysis-total"><div><span>Balance del mes</span><strong>+1.604,00 €</strong></div><span className="balance-chip"><Icon name="check" size={13} /> Positivo</span></div>
              <div className="analysis-chart" aria-hidden="true">
                <div className="analysis-y-labels"><span>3.000 €</span><span>2.000 €</span><span>1.000 €</span><span>0 €</span></div>
                <div className="analysis-plot">
                  <div className="analysis-line-grid"><i /><i /><i /></div>
                  <svg viewBox="0 0 600 180" preserveAspectRatio="none" role="presentation">
                    <defs><linearGradient id="chartFill" x1="0" x2="0" y1="0" y2="1"><stop offset="0%" stopColor="#0d9488" stopOpacity=".17" /><stop offset="100%" stopColor="#0d9488" stopOpacity="0" /></linearGradient></defs>
                    <path d="M0 130 C45 116 58 124 100 105 S158 82 200 98 S258 116 300 78 S355 89 400 62 S462 88 500 54 S558 48 600 24 L600 180 L0 180Z" fill="url(#chartFill)" />
                    <path d="M0 130 C45 116 58 124 100 105 S158 82 200 98 S258 116 300 78 S355 89 400 62 S462 88 500 54 S558 48 600 24" fill="none" stroke="#0d9488" strokeWidth="3" />
                    <path d="M0 151 C42 142 62 150 100 137 S162 124 200 140 S262 141 300 126 S360 138 400 111 S460 129 500 111 S554 101 600 92" fill="none" stroke="#94a3b8" strokeWidth="2" strokeDasharray="5 6" />
                    <circle cx="600" cy="24" r="5" fill="#fff" stroke="#0d9488" strokeWidth="3" />
                  </svg>
                  <div className="analysis-x-labels"><span>May</span><span>Jun</span><span>Jul</span><span>Ago</span><span>Sep</span><span>Oct</span></div>
                </div>
              </div>
              <div className="analysis-legend"><span><i /> Ingresos</span><span><i className="legend-dashed" /> Gastos</span><span className="chart-note">Ejemplo ilustrativo</span></div>
            </div>
          </div>
        </section>

        <section className="privacy-section section-shell" id="seguridad">
          <div className="privacy-top">
            <div className="privacy-icon"><Icon name="shield" size={26} /></div>
            <div className="privacy-copy">
              <span className="section-kicker">SEGURIDAD DE TU INFORMACIÓN</span>
              <h2>Tus datos, protegidos.</h2>
              <p>Tu información financiera es tuya y solo tuya. MisGastos almacena tus datos de forma segura, sin compartirlos con terceros. Acceso protegido, cifrado en tránsito y control total sobre tu información en todo momento.</p>
            </div>
          </div>
          <div className="privacy-features">
            <div className="privacy-feat">
              <span className="privacy-feat-icon"><Icon name="shield" size={20} /></span>
              <strong>Acceso protegido</strong>
              <span>Solo tú accedes a tu información financiera, en todo momento.</span>
            </div>
            <div className="privacy-feat">
              <span className="privacy-feat-icon"><Icon name="lock" size={20} /></span>
              <strong>Cifrado en tránsito</strong>
              <span>Tus datos viajan siempre cifrados entre el cliente y el servidor.</span>
            </div>
            <div className="privacy-feat">
              <span className="privacy-feat-icon"><Icon name="users" size={20} /></span>
              <strong>Sin terceros</strong>
              <span>Tu información nunca es compartida ni vendida a ningún tercero.</span>
            </div>
            <div className="privacy-feat">
              <span className="privacy-feat-icon"><Icon name="eye" size={20} /></span>
              <strong>Control total</strong>
              <span>Decide qué datos guardas y elimina tu información cuando quieras.</span>
            </div>
          </div>
        </section>


      </main>

      <footer className="site-footer">
        <div className="footer-inner"><Brand light /><span>© {new Date().getFullYear()} MisGastos. Todos los derechos reservados.</span><small>Queda prohibida la reproducción total o parcial sin autorización expresa.</small></div>
      </footer>
    </>
  );
}

createRoot(document.getElementById('root')).render(<App />);
