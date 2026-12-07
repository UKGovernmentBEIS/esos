FROM nginx:1.30-alpine

RUN rm /etc/nginx/conf.d/default.conf /etc/nginx/nginx.conf

COPY confs/nginx.conf confs/proxy_headers.conf confs/global_security_headers.conf confs/kill_cache.conf /etc/nginx/
COPY confs/entrypoint.sh /usr/local/bin/entrypoint.sh
COPY confs/esos.net.conf /etc/nginx/conf.d/esos.net.conf

ENTRYPOINT ["/bin/sh","/usr/local/bin/entrypoint.sh"]
