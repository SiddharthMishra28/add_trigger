<!doctype html>
<html>
<head>
  <meta charset="utf-8">
  <title>Report - ${pipelineRunId?if_exists!'Unknown'}</title>
  <style>
    body { font-family: "Segoe UI", Arial, sans-serif; margin: 24px; color: #1a1a1a; background: #f6f8fb; }
    header { background: linear-gradient(90deg, #0ea5e9, #2563eb); color: #fff; padding: 16px; border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,.15); }
    section { margin-top: 20px; background: #fff; border-radius: 10px; padding: 16px; }
    details { margin-bottom: 8px; }
    .kv { display:flex; margin:4px 0; }
    .k { width:220px; font-weight:600; color:#111827; }
    .v { flex:1; color:#374151; }
  </style>
</head>
<body>
<header>
  <h1>Pipeline Report</h1>
  <div>Pipeline: ${pipelineName}</div>
  <div>Run ID: ${pipelineRunId}</div>
  <div>Status: ${adfStatus}</div>
  <div>Elapsed: ${elapsed}</div>
</header>
<section>
  <h2>Payload</h2>
  <#function render obj>
    <#if obj?is_hash>
      <#assign res="">
      <#list obj?keys as k>
        <#assign res = res + "<details open><summary>" + k + "</summary><div style='padding-left:16px'>" + render(obj[k]) + "</div></details>">
      </#list>
      <#return res>
    <#elseif obj?is_sequence>
      <#assign out="<ol>">
      <#list obj as item>
        <#assign out = out + "<li>" + render(item) + "</li>">
      </#list>
      <#return out + "</ol>">
    <#else>
      <#return obj?string>
    </#if>
  </#function>
  ${render(jsonModel)?no_esc}
</section>
</body>
</html>
