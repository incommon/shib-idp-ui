import { defineConfig, loadEnv, transformWithEsbuild } from 'vite';
import react from '@vitejs/plugin-react';
import {resolve} from 'path';

export default defineConfig(({mode}) => {
  const env = loadEnv(mode, process.cwd(), '');
  const port = 4200;
  const { npm_config_path: context = '' } = env;
  const proxyport = 8080;
  const changeOrigin = true;
  const target = `http://localhost:${proxyport}/`;

  const baseProxy = {
    changeOrigin,
    target
  };

  const proxy = {
    [`${context}/api`]: {
      ...baseProxy,
      onProxyRes: function (proxyRes, req, res) {
          proxyRes.headers['Access-Control-Allow-Origin'] = '*';
      }
    },
    [`${context}/actuator`]: {
      ...baseProxy,
    },
    [`${context}/login`]: {
      ...baseProxy,
    },
    [`${context}/info`]: {
      ...baseProxy,
    },
    [`${context}/logout`]: {
      ...baseProxy,
    },
  };

  return ({
    // base: `${context ? context : "."}/`, Use this when deploying to a subdirectory in local development
    base: `./`,
    server:{
      port,
      proxy
    },
    resolve:{
      alias:{
        'src': resolve(__dirname,'src'),
        '~bootstrap': resolve(__dirname, 'node_modules/bootstrap'),
        '~react-bootstrap-typeahead': resolve(__dirname, 'node_modules/react-bootstrap-typeahead'),
      }
    },
    build: {
      outDir: 'build',
      assetsDir: 'static',
    },
    optimizeDeps: {
      force: true,
      esbuildOptions: {
        loader: {
          ".js": "jsx",
        },
      },
    },
    plugins: [
      {
        name: 'treat-js-as-jsx',
        async transform(code, id) {
          if (!id.match(/src\/.*\.js$/)) {
            return null;
          }
          return transformWithEsbuild(code, id, {
            loader: 'jsx',
            jsx: 'automatic',
          })
        },
      },
      react()
    ]
  })
});