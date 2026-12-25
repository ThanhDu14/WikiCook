import type { Plugin } from 'vite';

// A direct visit should start downloading its route in parallel with the app shell.
// Keep one SPA, with extra preload hints only for the main navigation destinations.
const destinations = {
  search: 'SearchResultsPage',
  'meal-planner': 'PlannerRoute',
  'shopping-list': 'ShoppingListPage',
  saved: 'CollectionsPage',
  home: 'HomePage',
};

export function pagePreloads(): Plugin {
  return {
    name: 'wikicook-page-preloads',
    apply: 'build',
    enforce: 'post',
    generateBundle(_, bundle) {
      const index = bundle['index.html'];
      if (index?.type !== 'asset') return;
      const html = index.source.toString();
      for (const [route, name] of Object.entries(destinations)) {
        const page = Object.values(bundle).find((file) => file.type === 'chunk' && file.name === name);
        if (!page) this.error('Missing route chunk for /' + route);
        const files = new Set<string>();
        function collect(fileName: string) {
          const chunk = bundle[fileName];
          if (chunk?.type !== 'chunk' || chunk.isEntry || files.has(fileName)) return;
          files.add(fileName);
          chunk.imports.forEach(collect);
        }
        collect(page.fileName);
        const hints = Array.from(files)
          .filter((file) => !html.includes('/' + file))
          .map((file) => '<link rel="modulepreload" crossorigin href="/' + file + '">');
        // The public featured feed supplies the hero image. The same-origin fetch
        // is shared with HomePage. Personalized searches still wait for SessionGate.
        if (route === 'home') hints.push('<link rel="preload" as="fetch" crossorigin href="/api/v1/recipes/featured">');
        this.emitFile({
          type: 'asset',
          fileName: route + '.html',
          source: html.replace('</head>', '  ' + hints.join('\n    ') + '\n  </head>'),
        });
      }
    },
  };
}
