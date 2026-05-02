$json = @'
[{"title":"菜鸟教程机器学习","url":"https://www.runoob.com/ml/ml-tutorial.html","description":"菜鸟教程机器学习完整教程，包含算法讲解和代码示例","icon":"el-icon-document","rating":5,"tag":"在线教程","featured":true}]
'@

$json = $json -replace '"', '\"'

$query = "UPDATE kg_knowledge_point SET external_links='$json' WHERE name='机器学习概述'"

$query | Out-File -FilePath "d:\aicourse1\database\add_runoob2.sql" -Encoding UTF8

Write-Host "SQL file created"
