import { describe, expect, it } from 'vitest'
import { circuitoCoincide, puntosANumero, sugerirPiloto, validarRevision } from './asociacion'

const inscriptos = [
  { pilotoId: 1, nombre: 'Tomás Ibarra', nickname: 'TIbarra', equipo: 'A' },
  { pilotoId: 2, nombre: 'Lucas Ferrero', nickname: 'LFerrero', equipo: 'B' },
  { pilotoId: 3, nombre: 'Lucas Ferrero', nickname: 'Lucas2', equipo: 'C' },
]

describe('sugerirPiloto', () => {
  it('sugiere por coincidencia exacta de nickname o nombre, sin importar acentos', () => {
    expect(sugerirPiloto('tibarra', inscriptos)).toBe(1)
    expect(sugerirPiloto('Tomas Ibarra', inscriptos)).toBe(1)
  })
  it('no sugiere ante ambigüedad o coincidencias parciales', () => {
    expect(sugerirPiloto('Lucas Ferrero', inscriptos)).toBeNull()
    expect(sugerirPiloto('Ibarra', inscriptos)).toBeNull()
  })
})

describe('validarRevision', () => {
  const ok = [
    { carId: 9, pilotoId: 1, posicion: 1, puntos: '25' },
    { carId: 4, pilotoId: 2, posicion: 2, puntos: '12,5' },
  ]
  it('acepta una revisión completa', () => {
    expect(validarRevision(ok)).toBeNull()
  })
  it('exige piloto, sin repetir pilotos ni posiciones y puntos válidos', () => {
    expect(validarRevision([{ ...ok[0], pilotoId: null }, ok[1]])).toMatch(/Asigná/)
    expect(validarRevision([ok[0], { ...ok[1], pilotoId: 1 }])).toMatch(/más de un/)
    expect(validarRevision([ok[0], { ...ok[1], posicion: 1 }])).toMatch(/repetidas/)
    expect(validarRevision([ok[0], { ...ok[1], puntos: '-3' }])).toMatch(/puntos/)
  })
  it('convierte puntos con coma decimal', () => {
    expect(puntosANumero('12,5')).toBe(12.5)
    expect(puntosANumero('')).toBeUndefined()
  })
})

describe('circuitoCoincide', () => {
  it('reconoce nombres internos de Assetto Corsa', () => {
    expect(circuitoCoincide('monza', 'Monza')).toBe(true)
    expect(circuitoCoincide('ks_nurburgring', 'Nürburgring GP')).toBe(true)
    expect(circuitoCoincide('spa', 'Spa-Francorchamps')).toBe(true)
    expect(circuitoCoincide('ks_barcelona', 'Barcelona-Catalunya')).toBe(true)
  })

  it('advierte cuando el archivo es de otro circuito', () => {
    expect(circuitoCoincide('monza', 'Imola')).toBe(false)
  })

  it('no advierte sin datos suficientes', () => {
    expect(circuitoCoincide('', 'Imola')).toBe(true)
    expect(circuitoCoincide('monza', null)).toBe(true)
  })
})
