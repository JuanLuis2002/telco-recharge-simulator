import { computed, ref } from 'vue'
import { getCustomerByDocument, getCustomerById, getCustomerByMsisdn } from '@/api/telcoApi'

export function useFrmBusquedaCliente() {
  const searchType = ref('msisdn')
  const searchValue = ref('50370001111')
  const loading = ref(false)
  const alertType = ref('warning')
  const alertMessage = ref('')
  const customer = ref(null)

  const searchTypes = [
    { title: 'MSISDN (linea)', value: 'msisdn' },
    { title: 'Documento', value: 'document' },
    { title: 'ID cliente', value: 'id' },
  ]

  const lines = computed(() => customer.value?.lines || [])

  function mensajeNoEncontrado(tipo, valor) {
    if (tipo === 'id') {
      return `No se encontro cliente con id ${valor}`
    }
    if (tipo === 'document') {
      return `No se encontro cliente con documento ${valor}`
    }
    return `No se encontro cliente con linea ${valor}`
  }

  async function buscar() {
    alertMessage.value = ''
    customer.value = null
    const value = searchValue.value?.trim()
    if (!value) {
      alertType.value = 'warning'
      alertMessage.value = 'Ingresa un valor para buscar.'
      return
    }

    if (searchType.value === 'id' && !/^\d+$/.test(value)) {
      alertType.value = 'warning'
      alertMessage.value =
        'El id de cliente debe ser un numero. Si buscas por documento, cambia el tipo a Documento.'
      return
    }

    loading.value = true
    try {
      if (searchType.value === 'id') {
        customer.value = await getCustomerById(value)
      } else if (searchType.value === 'document') {
        customer.value = await getCustomerByDocument(value)
      } else {
        customer.value = await getCustomerByMsisdn(value)
      }
    } catch (err) {
      if (err.status === 404 || err.status === 400) {
        alertType.value = 'warning'
        alertMessage.value =
          err.status === 404
            ? mensajeNoEncontrado(searchType.value, value)
            : 'Valor no valido para este tipo de busqueda. Revisa el tipo y el valor.'
      } else {
        alertType.value = 'error'
        alertMessage.value = 'No se pudo buscar el cliente.'
      }
    } finally {
      loading.value = false
    }
  }

  return {
    searchType,
    searchValue,
    loading,
    alertType,
    alertMessage,
    customer,
    searchTypes,
    lines,
    buscar,
  }
}
