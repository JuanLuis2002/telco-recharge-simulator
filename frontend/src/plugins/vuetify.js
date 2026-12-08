import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'

export default createVuetify({
  components,
  directives,
  theme: {
    defaultTheme: 'telcoDark',
    themes: {
      telcoDark: {
        dark: true,
        colors: {
          primary: '#2196F3',
          secondary: '#121212',
          background: '#0E0E0E',
          surface: '#1E1E1E',
          'surface-bright': '#2A2A2A',
          'on-surface': '#E8E8E8',
          'on-background': '#E8E8E8',
          error: '#EF5350',
          success: '#66BB6A',
          warning: '#FFA726',
          info: '#42A5F5',
        },
      },
    },
  },
  defaults: {
    VCard: {
      rounded: 'lg',
      elevation: 0,
      border: true,
    },
    VBtn: {
      rounded: 'md',
      elevation: 0,
    },
    VTextField: {
      variant: 'outlined',
      density: 'comfortable',
      color: 'primary',
    },
    VSelect: {
      variant: 'outlined',
      density: 'comfortable',
      color: 'primary',
    },
  },
})
