---
name: Fiscal Precision
colors:
  surface: '#f8f9ff'
  surface-dim: '#cbdbf5'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eff4ff'
  surface-container: '#e5eeff'
  surface-container-high: '#dce9ff'
  surface-container-highest: '#d3e4fe'
  on-surface: '#0b1c30'
  on-surface-variant: '#45464d'
  inverse-surface: '#213145'
  inverse-on-surface: '#eaf1ff'
  outline: '#76777d'
  outline-variant: '#c6c6cd'
  surface-tint: '#565e74'
  primary: '#000000'
  on-primary: '#ffffff'
  primary-container: '#131b2e'
  on-primary-container: '#7c839b'
  inverse-primary: '#bec6e0'
  secondary: '#006a61'
  on-secondary: '#ffffff'
  secondary-container: '#86f2e4'
  on-secondary-container: '#006f66'
  tertiary: '#000000'
  on-tertiary: '#ffffff'
  tertiary-container: '#002113'
  on-tertiary-container: '#009668'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dae2fd'
  primary-fixed-dim: '#bec6e0'
  on-primary-fixed: '#131b2e'
  on-primary-fixed-variant: '#3f465c'
  secondary-fixed: '#89f5e7'
  secondary-fixed-dim: '#6bd8cb'
  on-secondary-fixed: '#00201d'
  on-secondary-fixed-variant: '#005049'
  tertiary-fixed: '#6ffbbe'
  tertiary-fixed-dim: '#4edea3'
  on-tertiary-fixed: '#002113'
  on-tertiary-fixed-variant: '#005236'
  background: '#f8f9ff'
  on-background: '#0b1c30'
  surface-variant: '#d3e4fe'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '700'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
  data-mono:
    fontFamily: JetBrains Mono
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 4px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  container-max: 1440px
  gutter: 24px
---

## Brand & Style
The brand personality is rooted in "Informed Confidence." This design system balances the rigorous precision of financial data with an approachable, human-centric interface. The goal is to move away from the intimidating, dense spreadsheets of legacy finance and toward a structured, calm environment that empowers users to make decisions.

The design style is **Corporate / Modern** with a focus on high-density information clarity. It utilizes heavy whitespace, a logical hierarchy, and subtle depth to organize complex data sets. The aesthetic is "Optimized Professionalism"—it feels secure and institutional but remains fluid and contemporary through the use of soft edges and a refined color strategy.

## Colors
The palette is engineered for financial clarity and psychological security.
- **Primary (Deep Blue):** Used for navigation, primary headers, and core brand elements to establish trust and authority.
- **Secondary (Teal):** Used for interactive elements and highlights that sit between brand and action.
- **Success (Emerald Green):** Specifically reserved for positive financial growth, income, and "on-track" indicators.
- **Error (Soft Red):** Reserved for expenses, over-budget alerts, and critical warnings. 
- **Neutrals (Slate/Gray):** A range of cool grays provides the scaffolding for the interface, ensuring data remains the focal point without visual fatigue.

## Typography
This design system uses **Inter** for its exceptional legibility in data-heavy environments. The typeface features a large x-height, which aids in reading small numerals and labels common in financial dashboards.

For specific data points—such as transaction amounts, account balances, and ticker symbols—**JetBrains Mono** is introduced as a secondary font. This monospaced choice ensures that columns of numbers align perfectly, allowing the eye to scan and compare values rapidly without the "jumping" effect of proportional figures.

## Layout & Spacing
The design system utilizes a **12-column fluid grid** for desktop, constrained to a maximum width of 1440px to prevent excessive line lengths on ultra-wide monitors. 

- **Desktop:** 24px margins with 24px gutters.
- **Tablet:** 16px margins with 16px gutters.
- **Spacing Rhythm:** Based on a 4px baseline, but primarily using 8px increments (8, 16, 24, 32, 48, 64) to maintain consistent vertical rhythm.

Layouts should favor high-level "Overview" views that drill down into "Detail" views. Use side-rail navigation for persistent access to accounts, and top-bar breadcrumbs for deep-link navigation within transaction histories.

## Elevation & Depth
Visual hierarchy is established through **Tonal Layers** and **Ambient Shadows**. 

The background uses a light Slate (`#F8FAFC`), while primary content sits on white cards. These cards are elevated with a multi-layered shadow (0px 1px 3px rgba(0,0,0,0.1) and 0px 10px 15px -3px rgba(0,0,0,0.05)). This subtle depth distinguishes actionable data containers from the static background. 

Secondary containers or hover states should use a 1px border (`#E2E8F0`) rather than increasing shadow depth to maintain a "clean" and professional profile.

## Shapes
The shape language is consistently **Rounded (Level 2)**. 
- Standard components (buttons, inputs) utilize a **0.5rem (8px)** radius.
- Larger layout containers (cards, modal wrappers) utilize a **1rem (16px)** radius.

This specific rounding strike a balance: it’s soft enough to feel approachable and modern, but sharp enough to retain a sense of architectural structure and professional rigor.

## Components

### Buttons
- **Primary:** Solid Deep Blue (`#0F172A`) with white text. High contrast for core actions like "Add Transaction."
- **Secondary:** Ghost style with Teal (`#0D9488`) border and text.
- **Status-based:** Emerald green buttons for "Approve" or "Deposit"; Soft red for "Delete" or "Withdraw."

### Cards
Cards are the primary structural unit. Every card must have a white background, 16px rounded corners, and a 24px internal padding. Data visualizations within cards should be "edge-to-edge" on the bottom half where appropriate.

### Inputs & Tables
- **Inputs:** 8px rounded corners with a 1px border. Focus state is a 2px Teal ring.
- **Tables:** No vertical borders. Use 1px horizontal dividers. Zebra-striping is discouraged; use hover-state highlights on rows instead to maintain a clean look. 

### Data Visualization
- **Charts:** Use a 2px stroke for line charts. Fill areas with a 10% opacity gradient of the line color.
- **Progress Bars:** Use a thick 8px track with a rounded cap. Use the Secondary Teal for general progress and Emerald for "Savings Goals."