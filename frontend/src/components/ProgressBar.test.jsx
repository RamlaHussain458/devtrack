// @vitest-environment jsdom
import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import ProgressBar from './ProgressBar'

test('reports its progress', () => {
  render(<ProgressBar value={3} max={6} label="React" />)
  const bar = screen.getByRole('progressbar', { name: 'React' })
  expect(bar.getAttribute('aria-valuenow')).toBe('3')
})