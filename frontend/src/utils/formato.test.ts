import { describe, expect, it } from 'vitest'
import { aFechaHoraBackend, etiquetaEstado, formatearDiferencia, formatearPuntos, formatearTiempo, mensajeError } from './formato'

describe('formatearTiempo', () => {
  it('convierte milisegundos a m:ss.mmm', () => {
    expect(formatearTiempo(98907)).toBe('1:38.907')
    expect(formatearTiempo(5004)).toBe('0:05.004')
  })
  it('incluye horas en tiempos totales largos', () => {
    expect(formatearTiempo(3723456)).toBe('1:02:03.456')
  })
  it('muestra guion si no hay tiempo', () => {
    expect(formatearTiempo(null)).toBe('—')
    expect(formatearTiempo(0)).toBe('—')
  })
})

describe('puntos y diferencias', () => {
  it('no muestra decimales innecesarios', () => {
    expect(formatearPuntos(25)).toBe('25')
    expect(formatearPuntos(12.5)).toBe('12,5')
  })
  it('marca al líder y la diferencia del resto', () => {
    expect(formatearDiferencia(0, 1)).toBe('Líder')
    expect(formatearDiferencia(7, 2)).toBe('-7')
  })
})

describe('otros', () => {
  it('traduce estados', () => {
    expect(etiquetaEstado('EN_REVISION')).toBe('En revisión')
    expect(etiquetaEstado('DESCONOCIDO')).toBe('DESCONOCIDO')
  })
  it('agrega segundos al valor de datetime-local', () => {
    expect(aFechaHoraBackend('2026-12-20T21:00')).toBe('2026-12-20T21:00:00')
  })
  it('usa el mensaje del backend cuando existe', () => {
    expect(mensajeError({ response: { status: 409, data: { error: 'Ya publicada' } } })).toBe('Ya publicada')
    expect(mensajeError({ response: { status: 403 } })).toBe('No tenés permisos para esta operación.')
  })
})
