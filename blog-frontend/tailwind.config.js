/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        primary: '#FF6B9D',
        'primary-light': '#FF8EB8',
        'bg-light': '#FFF5F7',
        'bg-dark': '#1A1A2E',
        'card-dark': '#252540',
      },
      borderRadius: {
        'card': '12px',
        'pill': '9999px',
        'tag': '20px',
      },
    },
  },
  plugins: [],
}
