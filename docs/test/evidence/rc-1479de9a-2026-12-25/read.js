import http from 'k6/http';
import {check, sleep} from 'k6';
import {Rate} from 'k6/metrics';
const serverErrors = new Rate('http_5xx');
const paths = ['/recipes/search?q=pho%20bo','/recipes/search?q=canh%20chua','/recipes/featured','/recipes/search?sort=NEWEST','/recipes/search/options'];
export const options = {vus:100,duration:'10m',thresholds:{http_req_duration:['p(95)<500'],http_5xx:['rate<0.01'],checks:['rate==1']}};
export default function(){
 const r=http.get('http://127.0.0.1:29653/api/v1'+paths[(__VU+__ITER)%paths.length],{redirects:0});
 check(r,{'200 JSON':x=>x.status===200&&String(x.headers['Content-Type']).includes('application/json')});
 serverErrors.add(r.status>=500&&r.status<600);
 sleep(1);
}
