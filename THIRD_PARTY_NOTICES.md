# Avisos de terceiros

O APK `release` de O Segurança inclui bibliotecas de outros. Esta lista é a de
`.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath` a 24/12/2026, sem as
entradas que só fixam versões ou que não trazem ficheiro (89 bibliotecas). A licença de cada uma
foi lida no POM que o Gradle descarregou (ou no POM pai). Se uma dependência mudar, esta lista
tem de ser revista à mão. O código da própria app está em [LICENSE](LICENSE).

| Grupo | Bibliotecas e versões | Licença | Onde se leu |
|---|---|---|---|
| `androidx.activity` | activity 1.12.2, activity-compose 1.12.2, activity-ktx 1.12.2 | Apache 2.0 | POM |
| `androidx.annotation` | annotation-experimental 1.4.1, annotation-jvm 1.9.1 | Apache 2.0 | POM |
| `androidx.arch.core` | core-common 2.2.0, core-runtime 2.2.0 | Apache 2.0 | POM |
| `androidx.autofill` | autofill 1.0.0 | Apache 2.0 | POM |
| `androidx.collection` | collection-jvm 1.5.0, collection-ktx 1.5.0 | Apache 2.0 | POM |
| `androidx.concurrent` | concurrent-futures 1.1.0 | Apache 2.0 | POM |
| `androidx.core` | core 1.16.0, core-ktx 1.16.0, core-viewtree 1.0.0 | Apache 2.0 | POM |
| `androidx.customview` | customview 1.0.0, customview-poolingcontainer 1.0.0 | Apache 2.0 | POM |
| `androidx.datastore` | datastore-core-okio-jvm 1.1.7, datastore-preferences-proto 1.1.7 | Apache 2.0 | POM |
| `androidx.datastore` | datastore-preferences-external-protobuf 1.1.7 | BSD 3 cláusulas | POM |
| `androidx.documentfile` | documentfile 1.0.0 | Apache 2.0 | POM |
| `androidx.dynamicanimation` | dynamicanimation 1.0.0 | Apache 2.0 | POM |
| `androidx.emoji2` | emoji2 1.4.0 | Apache 2.0 | POM |
| `androidx.fragment` | fragment 1.1.0 | Apache 2.0 | POM |
| `androidx.graphics` | graphics-path 1.0.1 | Apache 2.0 | POM |
| `androidx.interpolator` | interpolator 1.0.0 | Apache 2.0 | POM |
| `androidx.legacy` | legacy-support-core-utils 1.0.0 | Apache 2.0 | POM |
| `androidx.lifecycle` | lifecycle-common-java8 2.9.4, lifecycle-common-jvm 2.9.4, lifecycle-livedata 2.9.4, lifecycle-livedata-core 2.9.4, lifecycle-livedata-core-ktx 2.9.4, lifecycle-process 2.9.4, lifecycle-viewmodel 2.9.4, lifecycle-viewmodel-ktx 2.9.4 | Apache 2.0 | POM |
| `androidx.loader` | loader 1.0.0 | Apache 2.0 | POM |
| `androidx.localbroadcastmanager` | localbroadcastmanager 1.0.0 | Apache 2.0 | POM |
| `androidx.print` | print 1.0.0 | Apache 2.0 | POM |
| `androidx.profileinstaller` | profileinstaller 1.4.0 | Apache 2.0 | POM |
| `androidx.savedstate` | savedstate-ktx 1.3.2 | Apache 2.0 | POM |
| `androidx.startup` | startup-runtime 1.1.1 | Apache 2.0 | POM |
| `androidx.tracing` | tracing 1.2.0 | Apache 2.0 | POM |
| `androidx.transition` | transition 1.6.0 | Apache 2.0 | POM |
| `androidx.versionedparcelable` | versionedparcelable 1.1.1 | Apache 2.0 | POM |
| `androidx.viewpager` | viewpager 1.0.0 | Apache 2.0 | POM |
| `androidx.window` | window 1.5.0 | Apache 2.0 | POM |
| `com.google.android` | annotations 4.1.1.4 | Apache 2.0 | POM |
| `com.google.android.gms` | play-services-base 18.9.0, play-services-basement 18.9.0, play-services-tasks 18.4.0 | Termos do Android SDK | POM |
| `com.google.code.findbugs` | jsr305 3.0.2 | Apache 2.0 | POM |
| `com.google.code.gson` | gson 2.14.0 | Apache 2.0 | POM |
| `com.google.errorprone` | error_prone_annotations 2.26.0 | Apache 2.0 | POM |
| `com.google.firebase` | firebase-annotations 18.0.0, firebase-appcheck-interop 18.0.0, firebase-common 23.0.0, firebase-components 20.0.0, firebase-database-collection 19.0.0, firebase-firestore 27.2.0, protolite-well-known-types 19.0.0 | Apache 2.0 | POM |
| `com.google.firebase` | firebase-auth-interop 19.0.2 | Termos do Android SDK | POM |
| `com.google.guava` | failureaccess 1.0.3, guava 33.6.0-android, listenablefuture 9999.0-empty-to-avoid-conflict-with-guava | Apache 2.0 | POM pai |
| `com.google.j2objc` | j2objc-annotations 3.1 | Apache 2.0 | POM |
| `com.google.protobuf` | protobuf-javalite 4.36.1 | BSD 3 cláusulas | POM pai |
| `com.google.re2j` | re2j 1.6 | Go (estilo BSD) | POM |
| `com.squareup.okio` | okio-jvm 3.4.0 | Apache 2.0 | POM |
| `io.grpc` | grpc-android 1.84.0, grpc-api 1.84.0, grpc-context 1.84.0, grpc-core 1.84.0, grpc-okhttp 1.84.0, grpc-protobuf-lite 1.84.0, grpc-stub 1.84.0, grpc-util 1.84.0 | Apache 2.0 | POM |
| `io.perfmark` | perfmark-api 0.27.0 | Apache 2.0 | POM |
| `javax.inject` | javax.inject 1 | Apache 2.0 | POM |
| `org.codehaus.mojo` | animal-sniffer-annotations 1.27 | MIT | POM pai |
| `org.jetbrains` | annotations 23.0.0 | Apache 2.0 | POM |
| `org.jetbrains.kotlin` | kotlin-android-extensions-runtime 1.9.22, kotlin-parcelize-runtime 1.9.22, kotlin-stdlib 2.4.10, kotlin-stdlib-jdk7 1.8.0, kotlin-stdlib-jdk8 1.8.0 | Apache 2.0 | POM |
| `org.jetbrains.kotlinx` | kotlinx-coroutines-android 1.10.2, kotlinx-coroutines-core-jvm 1.10.2, kotlinx-coroutines-play-services 1.10.2, kotlinx-serialization-core-jvm 1.7.3 | Apache 2.0 | POM |
| `org.jspecify` | jspecify 1.0.0 | Apache 2.0 | POM |

## Licenças

- **Apache 2.0:** o texto completo está em [LICENSE](LICENSE) e em
  <https://www.apache.org/licenses/LICENSE-2.0>.
- **Termos do Android SDK** (Google Play services e `firebase-auth-interop`): não são uma licença
  de código aberto. Estão em <https://developer.android.com/studio/terms.html>. O uso do serviço
  Firestore tem ainda os termos da Google (<https://firebase.google.com/terms>).
- Os pacotes da Google trazem o ficheiro `third_party_licenses.txt`, com os avisos do código de
  terceiros que contêm. Aqui só estão copiados os do MIT e do JSR 305.

## Por confirmar

- Ficheiros `NOTICE`: só foi visto o do gRPC. Para as outras bibliotecas Apache 2.0 não foi
  confirmado se têm um.
- `com.google.code.findbugs:jsr305`: o POM diz Apache 2.0, mas o aviso que a Google distribui é
  BSD (em baixo).
- Os textos do gRPC, do protobuf e do re2j foram lidos nas páginas dos projetos através de uma
  ferramenta de leitura e não foram comparados byte a byte com os originais.

## gRPC (NOTICE, versão 1.84.0)

<https://github.com/grpc/grpc-java/blob/v1.84.0/NOTICE.txt>

```text
Copyright 2014 The gRPC Authors

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.

-----------------------------------------------------------------------

This product contains a modified portion of 'OkHttp', an open source
HTTP & SPDY client for Android and Java applications, which can be obtained
at:

  * LICENSE:
    * okhttp/third_party/okhttp/LICENSE (Apache License 2.0)
  * HOMEPAGE:
    * https://github.com/square/okhttp
  * LOCATION_IN_GRPC:
    * okhttp/third_party/okhttp

This product contains a modified portion of 'Envoy', an open source
cloud-native high-performance edge/middle/service proxy, which can be
obtained at:

  * LICENSE:
    * xds/third_party/envoy/LICENSE (Apache License 2.0)
  * NOTICE:
    * xds/third_party/envoy/NOTICE
  * HOMEPAGE:
    * https://www.envoyproxy.io
  * LOCATION_IN_GRPC:
    * xds/third_party/envoy

This product contains a modified portion of 'protoc-gen-validate (PGV)',
an open source protoc plugin to generate polyglot message validators,
which can be obtained at:

  * LICENSE:
    * xds/third_party/protoc-gen-validate/LICENSE (Apache License 2.0)
  * NOTICE:
      * xds/third_party/protoc-gen-validate/NOTICE
  * HOMEPAGE:
    * https://github.com/envoyproxy/protoc-gen-validate
  * LOCATION_IN_GRPC:
    * xds/third_party/protoc-gen-validate

This product contains a modified portion of 'udpa',
an open source universal data plane API, which can be obtained at:

  * LICENSE:
    * xds/third_party/udpa/LICENSE (Apache License 2.0)
  * HOMEPAGE:
    * https://github.com/cncf/udpa
  * LOCATION_IN_GRPC:
    * xds/third_party/udpa
```

## Protocol Buffers (protobuf-javalite e a cópia dentro do DataStore)

<https://github.com/protocolbuffers/protobuf/blob/v36.1/LICENSE>

```text
Copyright 2008 Google Inc.  All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

    * Redistributions of source code must retain the above copyright
notice, this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above
copyright notice, this list of conditions and the following disclaimer
in the documentation and/or other materials provided with the
distribution.
    * Neither the name of Google Inc. nor the names of its
contributors may be used to endorse or promote products derived from
this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

Code generated by the Protocol Buffer compiler is owned by the owner
of the input file used when generating it.  This code is not
standalone and requires a support library to be linked with it.  This
support library is itself covered by the above license.
```

## RE2/J

<https://github.com/google/re2j/blob/re2j-1.6/LICENSE>

```text
This is a work derived from Russ Cox's RE2 in Go, whose license
http://golang.org/LICENSE is as follows:

Copyright (c) 2009 The Go Authors. All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

   * Redistributions of source code must retain the above copyright
     notice, this list of conditions and the following disclaimer.

   * Redistributions in binary form must reproduce the above copyright
     notice, this list of conditions and the following disclaimer in
     the documentation and/or other materials provided with the
     distribution.

   * Neither the name of Google Inc. nor the names of its contributors
     may be used to endorse or promote products derived from this
     software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```

## Animal Sniffer Annotations

```text
The MIT License

Copyright (c) 2008 Kohsuke Kawaguchi and codehaus.org.

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
```

## JSR 305

```text
Copyright (c) 2007-2009, JSR305 expert group
All rights reserved.

http://www.opensource.org/licenses/bsd-license.php

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

    * Redistributions of source code must retain the above copyright notice,
      this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above copyright notice,
      this list of conditions and the following disclaimer in the documentation
      and/or other materials provided with the distribution.
    * Neither the name of the JSR305 expert group nor the names of its
      contributors may be used to endorse or promote products derived from
      this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE
LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
POSSIBILITY OF SUCH DAMAGE.
```
