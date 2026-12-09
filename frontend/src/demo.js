// Set at build time for the public demo (see render.yaml). Off for local development and Docker Compose.
export const IS_DEMO = import.meta.env.VITE_DEMO === 'true'
