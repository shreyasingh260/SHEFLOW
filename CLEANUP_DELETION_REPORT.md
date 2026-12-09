# SheFlow Cleanup Deletion Report

Removed 70 files and 25 directories. The `frontend/` tree was confirmed to be the unrelated PortfolioPro Angular application; SheFlow's launcher and README use the React app in `sheflow-web/`.

## Directories removed

```text
frontend/
frontend/.angular/
frontend/.angular/cache/
frontend/.angular/cache/17.3.17/
frontend/.angular/cache/17.3.17/portfoliopro/
frontend/.angular/cache/17.3.17/vite/
frontend/.angular/cache/17.3.17/vite/deps/
frontend/src/
frontend/src/app/
frontend/src/app/auth/
frontend/src/app/features/
frontend/src/app/features/dashboard/
frontend/src/app/features/market-shock-lab/
frontend/src/app/features/portfolio-health/
frontend/src/app/features/settings/
frontend/src/app/features/tradelab/
frontend/src/app/features/tradelens/
frontend/src/app/layout/
frontend/src/app/market/
frontend/src/app/overview/
frontend/src/app/portfolio/
frontend/src/app/shared/
frontend/src/app/trade/
sheflow-web/dist/
sheflow-web/dist/assets/
```

## Files removed

```text
frontend/.angular/cache/17.3.17/portfoliopro/.tsbuildinfo
frontend/.angular/cache/17.3.17/vite/deps/@angular_common.js
frontend/.angular/cache/17.3.17/vite/deps/@angular_common.js.map
frontend/.angular/cache/17.3.17/vite/deps/@angular_common_http.js
frontend/.angular/cache/17.3.17/vite/deps/@angular_common_http.js.map
frontend/.angular/cache/17.3.17/vite/deps/@angular_core.js
frontend/.angular/cache/17.3.17/vite/deps/@angular_core.js.map
frontend/.angular/cache/17.3.17/vite/deps/@angular_forms.js
frontend/.angular/cache/17.3.17/vite/deps/@angular_forms.js.map
frontend/.angular/cache/17.3.17/vite/deps/@angular_platform-browser.js
frontend/.angular/cache/17.3.17/vite/deps/@angular_platform-browser.js.map
frontend/.angular/cache/17.3.17/vite/deps/@angular_router.js
frontend/.angular/cache/17.3.17/vite/deps/@angular_router.js.map
frontend/.angular/cache/17.3.17/vite/deps/_metadata.json
frontend/.angular/cache/17.3.17/vite/deps/chart__js.js
frontend/.angular/cache/17.3.17/vite/deps/chart__js.js.map
frontend/.angular/cache/17.3.17/vite/deps/chunk-E5ECCKE6.js
frontend/.angular/cache/17.3.17/vite/deps/chunk-E5ECCKE6.js.map
frontend/.angular/cache/17.3.17/vite/deps/chunk-FFY7VSBW.js
frontend/.angular/cache/17.3.17/vite/deps/chunk-FFY7VSBW.js.map
frontend/.angular/cache/17.3.17/vite/deps/chunk-FPUYUH6A.js
frontend/.angular/cache/17.3.17/vite/deps/chunk-FPUYUH6A.js.map
frontend/.angular/cache/17.3.17/vite/deps/chunk-PCGAWVWW.js
frontend/.angular/cache/17.3.17/vite/deps/chunk-PCGAWVWW.js.map
frontend/.angular/cache/17.3.17/vite/deps/chunk-TGVFEQZS.js
frontend/.angular/cache/17.3.17/vite/deps/chunk-TGVFEQZS.js.map
frontend/.angular/cache/17.3.17/vite/deps/chunk-WDMUDEB6.js
frontend/.angular/cache/17.3.17/vite/deps/chunk-WDMUDEB6.js.map
frontend/.angular/cache/17.3.17/vite/deps/package.json
frontend/.angular/cache/17.3.17/vite/deps/rxjs.js
frontend/.angular/cache/17.3.17/vite/deps/rxjs.js.map
frontend/angular.json
frontend/package.json
frontend/package-lock.json
frontend/src/app/api.ts
frontend/src/app/app.component.ts
frontend/src/app/app.config.ts
frontend/src/app/app.routes.ts
frontend/src/app/auth/auth.guard.ts
frontend/src/app/auth/auth.interceptor.ts
frontend/src/app/auth/auth.service.ts
frontend/src/app/auth/login.component.ts
frontend/src/app/auth/signup.component.ts
frontend/src/app/data.service.ts
frontend/src/app/features/dashboard/dashboard.component.ts
frontend/src/app/features/market-shock-lab/market-shock-lab.component.ts
frontend/src/app/features/portfolio-health/portfolio-health.component.ts
frontend/src/app/features/settings/settings.component.ts
frontend/src/app/features/tradelab/tradelab.component.ts
frontend/src/app/features/tradelens/tradelens.component.ts
frontend/src/app/layout/shell.component.ts
frontend/src/app/market/market.component.ts
frontend/src/app/models.ts
frontend/src/app/overview/overview.component.ts
frontend/src/app/portfolio/portfolio.component.ts
frontend/src/app/shared/chart.component.ts
frontend/src/app/shared/navbar.component.ts
frontend/src/app/trade/trade.component.ts
frontend/src/index.html
frontend/src/main.ts
frontend/src/styles.css
frontend/src/styles.scss
frontend/tsconfig.app.json
frontend/tsconfig.json
sheflow-web/dist/assets/dashboard-ref.jpg
sheflow-web/dist/assets/flora-mascot.mp4
sheflow-web/dist/assets/flora-ref.jpg
sheflow-web/dist/assets/index-l1itxNBT.css
sheflow-web/dist/assets/index-QF1F-Pdd.js
sheflow-web/dist/index.html
```

The two source reference images have different hashes and were retained; any copies under `sheflow-web/dist/` were removed with the generated build. No standalone generated documentation previews were found. Existing audit reports were retained.
