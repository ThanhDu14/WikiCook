// Viewer request (/media/*): /media/avatars/x.jpg -> object key avatars/x.jpg in the media bucket.
function handler(event) {
  var request = event.request;
  request.uri = request.uri.replace(/^\/media/, '') || '/';
  return request;
}
