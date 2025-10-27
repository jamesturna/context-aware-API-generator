[#ftl output_format="plainText" strip_whitespace=true]
package ${basePackage}.entity;

import jakarta.persistence.*;
[#if (entity.context["audit"])?? && entity.context["audit"]]
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;
[/#if]
import jakarta.validation.constraints.*;

@Entity
@Table(name = "${entity.name?lower_case}s")
[#if (entity.context["audit"])?? && entity.context["audit"]]
@EntityListeners(AuditingEntityListener.class)
[/#if]
public class ${entity.name} {

  [#assign idFieldName = "" /]
  [#assign idFieldType = "" /]
  [#list entity.fields![] as f]
    [#if (f.name?? && f.name?lower_case == "id") || (f.primary?? && f.primary)]
      [#assign idFieldName = f.name /]
      [#assign idFieldType = f.type /]
      [#break]
    [/#if]
  [/#list]

  [#if idFieldName?has_content]
  @Id
  [#assign t = (idFieldType!"")?lower_case /]
  [#if t == "long" || t == "integer"]
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  [/#if]
  @Column(name = "${idFieldName}", nullable = true)
  private ${idFieldType} ${idFieldName};
  [/#if]

  [#list entity.fields![] as f]
    [#if !(idFieldName?has_content && f.name == idFieldName)]
    [#if f.required?? && f.required]@NotNull
    [/#if][#if f.length?? && f.length.min??]@Size(min=${f.length.min})
    [/#if][#if f.length?? && f.length.max??]@Size(max=${f.length.max})
    [/#if]@Column(name = "${f.name}"[#if f.required?? && f.required], nullable = false[/#if][#if f.unique?? && f.unique], unique = true[/#if])
    private ${f.type} ${f.name};
    [/#if]
  [/#list]

  [#if (entity.context["audit"])?? && entity.context["audit"]]
  @CreatedDate
  @Column(updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  private Instant updatedAt;
  [/#if]

  [#if idFieldName?has_content]
  public ${idFieldType} get${idFieldName?cap_first}() { return ${idFieldName}; }
  public void set${idFieldName?cap_first}(${idFieldType} v) { this.${idFieldName} = v; }
  [/#if]
  [#list entity.fields![] as f]
    [#if !(idFieldName?has_content && f.name == idFieldName)]
    public ${f.type} get${f.name?cap_first}() { return ${f.name}; }
    public void set${f.name?cap_first}(${f.type} v) { this.${f.name} = v; }
    [/#if]
  [/#list]
  [#if (entity.context["audit"])?? && entity.context["audit"]]
  public java.time.Instant getCreatedAt(){return createdAt;}
  public void setCreatedAt(java.time.Instant v){this.createdAt=v;}
  public java.time.Instant getUpdatedAt(){return updatedAt;}
  public void setUpdatedAt(java.time.Instant v){this.updatedAt=v;}
  [/#if]
}
