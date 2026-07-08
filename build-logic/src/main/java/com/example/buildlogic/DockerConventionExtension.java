package com.example.buildlogic;

import javax.inject.Inject;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;

public abstract class DockerConventionExtension {
  private static final long serialVersionUID = 1L;
  private final MapProperty<String, String> baseImages;
  private final Property<String> baseImageName;
  private final Property<String> baseImageSource;
  private final Property<String> baseImage;
  private final Property<String> imageName;
  private final Property<String> imageTag;
  private final Property<String> user;
  private final ListProperty<String> jvmFlags;
  private final MapProperty<String, String> labels;

  @Inject
  public DockerConventionExtension(ObjectFactory objects) {
    this.baseImages = objects.mapProperty(String.class, String.class);
    this.baseImageName = objects.property(String.class);
    this.baseImageSource = objects.property(String.class);
    this.baseImage = objects.property(String.class);
    this.imageName = objects.property(String.class);
    this.imageTag = objects.property(String.class);
    this.user = objects.property(String.class);
    this.jvmFlags = objects.listProperty(String.class);
    this.labels = objects.mapProperty(String.class, String.class);
  }

  public MapProperty<String, String> getBaseImages() {
    return baseImages;
  }

  public Property<String> getBaseImageName() {
    return baseImageName;
  }

  public Property<String> getBaseImageSource() {
    return baseImageSource;
  }

  public Property<String> getBaseImage() {
    return baseImage;
  }

  public Property<String> getImageName() {
    return imageName;
  }

  public Property<String> getImageTag() {
    return imageTag;
  }

  public Property<String> getUser() {
    return user;
  }

  public ListProperty<String> getJvmFlags() {
    return jvmFlags;
  }

  public MapProperty<String, String> getLabels() {
    return labels;
  }
}
