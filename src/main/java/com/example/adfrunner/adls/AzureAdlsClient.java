package com.example.adfrunner.adls;

import com.azure.identity.ClientSecretCredentialBuilder;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.file.datalake.DataLakeFileSystemClient;
import com.azure.storage.file.datalake.DataLakeServiceClient;
import com.azure.storage.file.datalake.DataLakeServiceClientBuilder;
import com.azure.storage.file.datalake.models.DataLakeStorageException;
import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.exception.AdlsException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Azure SDK backed ADLS client. */
public class AzureAdlsClient implements AdlsClient {
  private final DataLakeServiceClient serviceClient;

  public AzureAdlsClient(AppConfig config) {
    DataLakeServiceClientBuilder builder =
        new DataLakeServiceClientBuilder()
            .endpoint("https://" + config.azure.storageAccount + ".dfs.core.windows.net");
    if (config.azure.useManagedIdentity) {
      builder.credential(new DefaultAzureCredentialBuilder().build());
    } else {
      builder.credential(
          new ClientSecretCredentialBuilder()
              .tenantId(config.azure.tenantId)
              .clientId(config.azure.clientId)
              .clientSecret(config.azure.clientSecret)
              .build());
    }
    this.serviceClient = builder.buildClient();
  }

  @Override
  public InputStream readFile(String container, String path) {
    try {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      fs(container).getFileClient(path).read(out);
      return new ByteArrayInputStream(out.toByteArray());
    } catch (DataLakeStorageException e) {
      throw new AdlsException("Failed reading ADLS file " + path, e);
    }
  }

  @Override
  public void writeFile(String container, String path, InputStream content, boolean overwrite) {
    try {
      byte[] bytes = content.readAllBytes();
      var file = fs(container).getFileClient(path);
      if (!file.exists()) {
        file.create();
      }
      file.append(new ByteArrayInputStream(bytes), 0, bytes.length);
      file.flush(bytes.length, overwrite);
    } catch (IOException | DataLakeStorageException e) {
      throw new AdlsException("Failed writing ADLS file " + path, e);
    }
  }

  @Override
  public boolean fileExists(String container, String path) {
    return fs(container).getFileClient(path).exists();
  }

  @Override
  public void copyFile(String srcContainer, String srcPath, String tgtContainer, String tgtPath) {
    try (InputStream input = readFile(srcContainer, srcPath)) {
      writeFile(tgtContainer, tgtPath, input, true);
    } catch (IOException e) {
      throw new AdlsException("Failed to copy file", e);
    }
  }

  private DataLakeFileSystemClient fs(String container) {
    return serviceClient.getFileSystemClient(container);
  }
}
