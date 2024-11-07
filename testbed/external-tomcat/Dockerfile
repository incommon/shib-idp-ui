FROM ubuntu:20.04 as install

ARG IDP_VERSION=5.1.3
ARG SHIBUI_VERSION=2.0.5
ARG TOMCAT_VERSION=10.1.28
ARG JSTL_VERSION=2.0.0

COPY keys/corretto.key /tmp/corretto.key
COPY keys/SHIB_PGP_KEYS /tmp/SHIB_PGP_KEYS
COPY keys/TOMCAT_PGP_KEYS /tmp/TOMCAT_PGP_KEYS

RUN apt update \
 && apt install -y gnupg software-properties-common curl gnupg rsyslog rsyslog-relp rsyslog-gnutls\
 && gpg --import /tmp/SHIB_PGP_KEYS \
 && gpg --import /tmp/TOMCAT_PGP_KEYS

RUN apt-key add /tmp/corretto.key \
 && add-apt-repository 'deb https://apt.corretto.aws stable main' \
 && apt update \
 && apt install -y java-17-amazon-corretto-jdk

RUN apt install -y python3-pip \
 && python3 -m pip install --upgrade pip \
 && python3 -m pip install awscli \
 && python3 -m pip install supervisor

RUN curl https://shibboleth.net/downloads/identity-provider/$IDP_VERSION/shibboleth-identity-provider-$IDP_VERSION.tar.gz -o shibboleth-identity-provider-$IDP_VERSION.tar.gz \
 && curl https://shibboleth.net/downloads/identity-provider/$IDP_VERSION/shibboleth-identity-provider-$IDP_VERSION.tar.gz.asc -o shibboleth-identity-provider-$IDP_VERSION.tar.gz.asc \
 && gpg --verify shibboleth-identity-provider-$IDP_VERSION.tar.gz.asc shibboleth-identity-provider-$IDP_VERSION.tar.gz \
 && tar -zxvf shibboleth-identity-provider-$IDP_VERSION.tar.gz -C /opt \
 && /opt/shibboleth-identity-provider-$IDP_VERSION/bin/install.sh \
    --noPrompt \
    --sealerPassword password \
    --targetDir /opt/shibboleth-idp \
    --hostName hostname.com \
    --entityID http://hostname.com/idp \
    --keystorePassword password \
    --scope scope
    
RUN curl -L https://archive.apache.org/dist/tomcat/tomcat-10/v$TOMCAT_VERSION/bin/apache-tomcat-$TOMCAT_VERSION.tar.gz -o apache-tomcat-$TOMCAT_VERSION.tar.gz \
    && curl https://archive.apache.org/dist/tomcat/tomcat-10/v$TOMCAT_VERSION/bin/apache-tomcat-$TOMCAT_VERSION.tar.gz.asc -o apache-tomcat-$TOMCAT_VERSION.tar.gz.asc \
    && gpg --verify apache-tomcat-$TOMCAT_VERSION.tar.gz.asc apache-tomcat-$TOMCAT_VERSION.tar.gz \
    && tar -zxvf apache-tomcat-$TOMCAT_VERSION.tar.gz -C /opt \
    && rm apache-tomcat-$TOMCAT_VERSION.tar.gz \
    && mv /opt/apache-tomcat-$TOMCAT_VERSION/ /opt/tomcat \
    && rm -rf /opt/tomcat/webapps/

#JSTL is needed for the idp status page
RUN mkdir -p /opt/shibboleth-idp/edit-webapp/WEB-INF/lib/

RUN jstl_hash="377ec3878354cb2c1f96f99031728773c8e2603b"; \
    curl -L https://repo1.maven.org/maven2/org/glassfish/web/jakarta.servlet.jsp.jstl/$JSTL_VERSION/jakarta.servlet.jsp.jstl-$JSTL_VERSION.jar -o jakarta.servlet.jsp.jstl-$JSTL_VERSION.jar \
    && echo "$jstl_hash jakarta.servlet.jsp.jstl-$JSTL_VERSION.jar" | sha1sum -c - \
    && mv jakarta.servlet.jsp.jstl-$JSTL_VERSION.jar /opt/shibboleth-idp/edit-webapp/WEB-INF/lib/

RUN jstl_api_hash="80e6440f16ae9e26e99f3c25cd31b41b477188ad"; \
    curl -L https://repo1.maven.org/maven2/jakarta/servlet/jsp/jstl/jakarta.servlet.jsp.jstl-api/$JSTL_VERSION/jakarta.servlet.jsp.jstl-api-$JSTL_VERSION.jar -o jakarta.servlet.jsp.jstl-api-$JSTL_VERSION.jar \
    && echo "$jstl_api_hash jakarta.servlet.jsp.jstl-api-$JSTL_VERSION.jar" | sha1sum -c - \
    && mv jakarta.servlet.jsp.jstl-api-$JSTL_VERSION.jar /opt/shibboleth-idp/edit-webapp/WEB-INF/lib/

RUN useradd tomcat -U -s /bin/false
RUN adduser syslog tomcat

COPY conf/supervisord.conf /usr/local/etc/
COPY conf/shibui/ /opt/shibui/
COPY conf/shibboleth-idp/ /opt/shibboleth-idp/
COPY conf/tomcat/ /opt/tomcat/
COPY usr-local-bin/ /usr/local/bin/

#Enable ShibUI.
RUN mkdir /opt/tomcat/webapps
RUN curl -o /opt/tomcat/webapps/shibui.war -L https://github.internet2.edu/TIER/shib-idp-ui/releases/download/v$SHIBUI_VERSION/shibui-$SHIBUI_VERSION.war
RUN mkdir -p /opt/shibboleth-idp/metadata/dynamic \
 && mkdir -p /opt/shibboleth-idp/conf/dynamic \
 && mkdir -p /opt/shibui
 
RUN chmod 750 /usr/local/bin/run-tomcat.sh \
 && chown -R root:tomcat /opt \
 && chmod -R o-rwx /opt \
 && chmod 750 /opt/tomcat/bin/catalina.sh \
 && chmod -R 750 /opt/shibboleth-idp/bin \
 && chmod 750 /opt/shibboleth-idp/bin/*.sh \
 && chown -R root:tomcat /opt/shibboleth-idp/metadata/ 

EXPOSE 8443

ENV JAVA_HOME=/usr
ENV LANG C.UTF-8
ENV LC_ALL C.UTF-8

ENTRYPOINT ["/usr/local/bin/supervisord"]
