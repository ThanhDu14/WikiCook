// Viewer request (default behavior, S3 web): client-side routes such as /shopping-list
// have no file extension, so they get index.html. /api/* and /media/* never reach this function.
function handler(event) {
  var request = event.request;
  var uri = request.uri;
  var lastSegment = uri.substring(uri.lastIndexOf('/') + 1);
  if (lastSegment.indexOf('.') === -1) {
    request.uri = '/index.html';
  }
  return request;
}
