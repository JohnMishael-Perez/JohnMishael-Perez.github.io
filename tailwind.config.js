/** @type {import('tailwindcss').Config} */
module.exports = {
  darkMode: 'class',
  content: [
    "./src/main/resources/templates/**/*.html",
    "./src/main/resources/static/js/**/*.js"
  ],
  theme: {
    extend: {
      colors: {
        // Token-driven colors resolve to CSS variables (defaults live in
        // tailwind-input.css, overridden per site by /css/theme.css).
        'primary': 'rgb(var(--c-primary) / <alpha-value>)',
        'on-primary': '#151515',
        'primary-container': '#3A0A00',
        'on-primary-container': '#FFDBD1',
        'secondary': 'rgb(var(--c-secondary) / <alpha-value>)',
        'on-secondary': '#FFFFFF',
        'accent': 'rgb(var(--c-accent) / <alpha-value>)',
        'surface': 'rgb(var(--c-background) / <alpha-value>)',
        'on-surface': 'rgb(var(--c-text) / <alpha-value>)',
        'surface-container-low': 'rgb(var(--c-alternate) / <alpha-value>)',
        'surface-container': '#212020',
        'surface-container-high': '#2B2A2A',
        'on-surface-variant': 'rgb(var(--c-muted) / <alpha-value>)',
        'outline': 'rgb(var(--c-border) / <alpha-value>)',
        'outline-variant': '#474646',
        'error': '#FF5449',
        'on-error': '#151515',
        'success': '#4ADE80',
        'on-success': '#151515',
        'warning': '#FBBF24',
        'on-warning': '#151515',
      },
      borderRadius: {
        'none': '0px',
        'sm': '2px',
        'DEFAULT': '4px',
        'md': '6px',
        'lg': '8px',
        'full': '9999px',
      },
      spacing: {
        'gutter-xs': '4px',
        'gutter-sm': '8px',
        'gutter-md': '16px',
        'gutter-lg': '24px',
        'gutter-xl': '32px',
        'section': '80px',
        'page-margin': '48px',
      },
      fontFamily: {
        'display': ['var(--font-heading)', '"Anton"', 'sans-serif'],
        'headline': ['var(--font-heading)', '"Anton"', 'sans-serif'],
        'title': ['var(--font-body)', '"Inter"', 'sans-serif'],
        'body': ['var(--font-body)', '"Inter"', 'sans-serif'],
        'label': ['var(--font-body)', '"Inter"', 'sans-serif'],
        'mono': ['var(--font-mono)', '"Source Code Pro"', 'monospace'],
      },
      fontSize: {
        'display-hero': ['160px', { lineHeight: '144px', letterSpacing: '-2px', fontWeight: '400' }],
        'display-hero-mobile': ['32px', { lineHeight: '34px', letterSpacing: '-0.5px', fontWeight: '400' }],
        'display-lg': ['64px', { lineHeight: '68px', letterSpacing: '-0.5px', fontWeight: '400' }],
        'display-lg-mobile': ['32px', { lineHeight: '36px', letterSpacing: '0px', fontWeight: '400' }],
        'headline-lg': ['40px', { lineHeight: '44px', letterSpacing: '0px', fontWeight: '400' }],
        'headline-lg-mobile': ['28px', { lineHeight: '32px', letterSpacing: '0px', fontWeight: '400' }],
        'headline-md': ['24px', { lineHeight: '32px', letterSpacing: '-0.25px', fontWeight: '600' }],
        'title-lg': ['18px', { lineHeight: '26px', letterSpacing: '0px', fontWeight: '600' }],
        'title-md': ['15px', { lineHeight: '22px', letterSpacing: '0px', fontWeight: '600' }],
        'body-lg': ['16px', { lineHeight: '26px', letterSpacing: '0px', fontWeight: '400' }],
        'body-md': ['14px', { lineHeight: '22px', letterSpacing: '0px', fontWeight: '400' }],
        'body-sm': ['13px', { lineHeight: '20px', letterSpacing: '0px', fontWeight: '400' }],
        'label-lg': ['13px', { lineHeight: '18px', letterSpacing: '0.5px', fontWeight: '600' }],
        'label-md': ['12px', { lineHeight: '16px', letterSpacing: '0.5px', fontWeight: '500' }],
        'label-sm': ['11px', { lineHeight: '14px', letterSpacing: '0.8px', fontWeight: '500' }],
        'mono-sm': ['12px', { lineHeight: '18px', letterSpacing: '0.4px', fontWeight: '500' }],
      },
      transitionDuration: {
        'state-change': '120ms',
        'surface-enter': '220ms',
      },
      transitionDelay: {
        'state-change': '0ms',
        'surface-enter': '0ms',
      },
      transitionTimingFunction: {
        'state-change': 'ease-out',
        'surface-enter': 'cubic-bezier(0.2, 0, 0, 1)',
      },
    },
  },
  plugins: [
    require('@tailwindcss/forms'),
    require('@tailwindcss/container-queries'),
  ],
  
};
