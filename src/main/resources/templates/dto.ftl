package ${basePackage}.dto;

public class ${entity.name}Dto {

    <#list entity.fields as f>
        <#assign sensitive = (f.sensitive?? && f.sensitive) || (f.name?lower_case == "password")>
        <#if !sensitive>
            private ${f.type} ${f.name};
        </#if>
    </#list>

    <#list entity.fields as f>
        <#assign sensitive = (f.sensitive?? && f.sensitive) || (f.name?lower_case == "password")>
        <#if !sensitive>
            public ${f.type} get${f.name?cap_first}(){return ${f.name};}
            public void set${f.name?cap_first}(${f.type} v){this.${f.name}=v;}
        </#if>
    </#list>
}
