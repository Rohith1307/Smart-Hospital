/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        navy: '#0a1628', teal: '#00b5d8', blue: '#1a56db',
        'light-blue': '#e8f4fd', canvas: '#e9eff2', muted: '#52657a',
      },
      fontFamily: { display: ['Samsung Sans', 'sans-serif'], body: ['Open Sans', 'sans-serif'] },
      borderRadius: { card: '24px', field: '16px' },
      maxWidth: { content: '1200px' },
    },
  },
  plugins: [],
};
