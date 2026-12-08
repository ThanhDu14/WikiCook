// Compares the live /v3/api-docs of the backend with a contracts/openapi.yaml of a Spec Kit feature (spec 010 T183, spec 011 T136).
//
//   node tools/openapi-compare/compare.mjs specs/011-user-profile-dietary/contracts/openapi.yaml http://localhost:8080/v3/api-docs "^/(me|profiles|account-closure|media/avatars|ingredients)"
//
// Reports, for every path + method of the contract: missing in the code, another operationId, response status codes of the
// contract that the code does not declare, and request body fields that differ. Then the routes of the code that match the
// optional path pattern and that the contract does not know. js-yaml is taken from src/frontend/node_modules (no new dependency).
import { createRequire } from 'node:module';
import { readFileSync } from 'node:fs';

const require = createRequire(new URL('../../src/frontend/package.json', import.meta.url));
const yaml = require('js-yaml');

const [, , contractFile, liveUrl, pattern] = process.argv;
if (!contractFile || !liveUrl) {
  console.error('usage: compare.mjs <contract openapi.yaml> <live /v3/api-docs url> [path regex to scan the code for extra routes]');
  process.exit(2);
}

const contract = yaml.load(readFileSync(contractFile, 'utf8'));
const live = await (await fetch(liveUrl)).json();
const base = (contract.servers?.[0]?.url ?? '/api/v1').replace(/\/$/, '');
const METHODS = ['get', 'post', 'put', 'patch', 'delete'];

const resolve = (doc, node) => {
  let current = node;
  while (current && current.$ref) {
    current = current.$ref.replace(/^#\//, '').split('/').reduce((object, key) => object?.[key], doc);
  }
  return current;
};

/** Property names of the JSON (or multipart) request body, one level deep, with allOf merged. */
function bodyFields(doc, operation) {
  const content = resolve(doc, operation.requestBody)?.content ?? {};
  const media = content['application/json'] ?? Object.values(content)[0];
  const fields = new Set();
  const visit = (schema) => {
    const resolved = resolve(doc, schema);
    if (!resolved) return;
    Object.keys(resolved.properties ?? {}).forEach((name) => fields.add(name));
    (resolved.allOf ?? []).forEach(visit);
  };
  visit(media?.schema);
  return fields;
}

const normalize = (path) => path.replace(/\{([^}:]+)(:[^}]*)?\}/g, '{$1}');
const livePaths = new Map(Object.entries(live.paths).map(([path, item]) => [normalize(path), item]));

const problems = [];
const checked = [];
for (const [path, item] of Object.entries(contract.paths)) {
  const full = normalize(base + path);
  for (const method of METHODS.filter((m) => item[m])) {
    const where = `${method.toUpperCase()} ${full}`;
    const code = livePaths.get(full)?.[method];
    if (!code) {
      problems.push(`${where}: in the contract, not in the code`);
      continue;
    }
    const spec = item[method];
    if (spec.operationId && spec.operationId !== code.operationId) {
      problems.push(`${where}: operationId contract "${spec.operationId}", code "${code.operationId}"`);
    }
    const wanted = Object.keys(spec.responses ?? {}).filter((status) => /^\d+$/.test(status));
    const declared = Object.keys(code.responses ?? {});
    const noStatus = wanted.filter((status) => !declared.includes(status));
    if (noStatus.length > 0 && wanted.some((status) => status.startsWith('2') && !declared.includes(status))) {
      problems.push(`${where}: success status ${wanted.filter((s) => s.startsWith('2')).join(',')} of the contract, code declares ${declared.join(',')}`);
    }
    const contractFields = bodyFields(contract, spec);
    const codeFields = bodyFields(live, code);
    if (contractFields.size > 0 || codeFields.size > 0) {
      const onlyContract = [...contractFields].filter((name) => !codeFields.has(name));
      const onlyCode = [...codeFields].filter((name) => !contractFields.has(name));
      if (onlyContract.length > 0 || onlyCode.length > 0) {
        problems.push(`${where}: request fields only in the contract [${onlyContract}], only in the code [${onlyCode}]`);
      }
    }
    checked.push(where);
  }
}

const extra = [];
if (pattern) {
  const scan = new RegExp(pattern);
  const known = new Set(Object.keys(contract.paths).flatMap((path) => METHODS.filter((m) => contract.paths[path][m]).map((m) => `${m} ${normalize(base + path)}`)));
  for (const [path, item] of livePaths) {
    if (!path.startsWith(base) || !scan.test(path.slice(base.length))) continue;
    for (const method of METHODS.filter((m) => item[m])) {
      if (!known.has(`${method} ${path}`)) extra.push(`${method.toUpperCase()} ${path}: in the code (${item[method].operationId}), not in the contract`);
    }
  }
}

console.log(`${checked.length} operations of the contract found in the code`);
[...problems, ...extra].forEach((line) => console.log(`DIFF ${line}`));
console.log(problems.length + extra.length === 0 ? 'no difference' : `${problems.length + extra.length} difference(s)`);
