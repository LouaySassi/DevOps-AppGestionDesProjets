Put extra root certificates (`*.crt`) here before `docker build` if your network inspects TLS
(for example a corporate proxy). They are trusted by `npm ci` inside the image.
`*.crt` files in this folder are ignored by Git.
