$introBytes = [System.Text.Encoding]::UTF8.GetBytes(@'
## What is Machine Learning

Machine Learning (ML) is a branch of AI that enables computer systems to learn from data and improve automatically.

### ML vs Traditional Programming

| Traditional Programming | Machine Learning |
|-------------------------|-----------------|
| Programmers write explicit rules | Computers learn rules from data |
| Example: Calculator | Example: Spam detection |

### Three Core Elements

1. **Data**: The fuel of ML - Training data, Test data, Real data
2. **Algorithm**: Supervised, Unsupervised, Reinforcement Learning
3. **Model**: Training and Inference process

### Applications

ML is widely used in recommendation systems, image recognition, speech recognition, autonomous driving, and more.
'@)

$introBase64 = [Convert]::ToBase64String($introBytes)
Write-Host "Base64 intro length: $($introBase64.Length)"
