[#ftl output_format="plainText" strip_whitespace=true]
openapi: 3.0.3
info:
  title: ${entity.name} API
  version: 1.0.0

[#assign fields = entity.fields![] /]

paths:
  /api/${entity.name?lower_case}s:
    get:
      summary: List ${entity.name}
      responses:
        '200':
          description: OK
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/${entity.name}'
    post:
      summary: Create ${entity.name}
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/${entity.name}'
      responses:
        '201': { description: Created }

  /api/${entity.name?lower_case}s/{id}:
    get:
      summary: Get ${entity.name} by id
      parameters:
        - name: id
          in: path
          required: true
          schema: { type: integer, format: int64 }
      responses:
        '200':
          description: OK
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/${entity.name}'
    put:
      summary: Update ${entity.name}
      parameters:
        - name: id
          in: path
          required: true
          schema: { type: integer, format: int64 }
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/${entity.name}'
      responses:
        '200': { description: Updated }
    delete:
      summary: Delete ${entity.name}
      parameters:
        - name: id
          in: path
          required: true
          schema: { type: integer, format: int64 }
      responses:
        '204': { description: No Content }

components:
  schemas:
    ${entity.name}:
      type: object
      properties:
      [#list fields as f]
        [#if f?? && f.name??]
        ${f.name}:
          [#assign t = (f.type!"")?lower_case /]
          [#if t == "string"]
            type: string
          [#elseif t == "integer"]
            type: integer
            format: int32
          [#elseif t == "long"]
            type: integer
            format: int64
          [#elseif t == "double" || t == "bigdecimal"]
            type: number
            format: double
          [#elseif t == "boolean"]
            type: boolean
          [#elseif t == "localdatetime" || t == "instant" || t == "offsetdatetime"]
            type: string
            format: date-time
          [#else]
            type: string
          [/#if]
        [/#if]
      [/#list]

      [#assign requiredNames = [] /]
      [#list fields as rf]
        [#if rf?? && rf.required?? && rf.required && rf.name??]
          [#assign requiredNames = requiredNames + [ rf.name ] /]
        [/#if]
      [/#list]
      [#if requiredNames?size > 0]
      required:
      [#list requiredNames as rn]
        - ${rn}
      [/#list]
      [#else]
      required: [ ]
      [/#if]
