import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from './App';

// react-markdown is ESM-only (incompatible with CRA5's Jest 27).
// It is not needed for this routing test, so stub it.
jest.mock('react-markdown', () => ({
  __esModule: true,
  default: () => null,
}));

test('renders the login page for unauthenticated users', () => {
  localStorage.clear();

  render(
    <MemoryRouter initialEntries={['/']}>
      <App />
    </MemoryRouter>
  );

  expect(screen.getByRole('heading', { name: /login/i })).toBeInTheDocument();
});
