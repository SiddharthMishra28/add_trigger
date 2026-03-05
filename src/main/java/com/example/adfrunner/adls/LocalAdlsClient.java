package com.example.adfrunner.adls;

import com.example.adfrunner.exception.AdlsException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Local filesystem-backed implementation for development/testing. */
public class LocalAdlsClient implements AdlsClient {
  private final Path root;

  public LocalAdlsClient(Path root) {
    this.root = root;
  }

  @Override
  public InputStream readFile(String container, String path) {
    try {
      return Files.newInputStream(resolve(container, path));
    } catch (IOException e) {
      throw new AdlsException("Local read failed", e);
    }
  }

  @Override
  public void writeFile(String container, String path, InputStream content, boolean overwrite) {
    try {
      Path target = resolve(container, path);
      Files.createDirectories(target.getParent());
      Files.copy(content, target, overwrite ? StandardCopyOption.REPLACE_EXISTING : StandardCopyOption.COPY_ATTRIBUTES);
    } catch (IOException e) {
      throw new AdlsException("Local write failed", e);
    }
  }

  @Override
  public boolean fileExists(String container, String path) {
    return Files.exists(resolve(container, path));
  }

  @Override
  public void copyFile(String srcContainer, String srcPath, String tgtContainer, String tgtPath) {
    try {
      Path src = resolve(srcContainer, srcPath);
      Path tgt = resolve(tgtContainer, tgtPath);
      Files.createDirectories(tgt.getParent());
      Files.copy(src, tgt, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      throw new AdlsException("Local copy failed", e);
    }
  }

  private Path resolve(String container, String path) {
    return root.resolve(container).resolve(path);
  }
}
